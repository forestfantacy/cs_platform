package tech.yummy.chatbot.service.manual.queue.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.constant.manual.ManualRedisKeys;
import tech.yummy.chatbot.controller.dto.manual.AssignmentResultDTO;
import tech.yummy.chatbot.dao.manual.AgentDao;
import tech.yummy.chatbot.dao.manual.AgentSkillGroupDao;
import tech.yummy.chatbot.dao.manual.ManualSessionDao;
import tech.yummy.chatbot.dao.manual.SessionQueueDao;
import tech.yummy.chatbot.domain.manual.entity.Agent;
import tech.yummy.chatbot.domain.manual.entity.AgentSkillGroup;
import tech.yummy.chatbot.domain.manual.entity.SessionQueue;
import tech.yummy.chatbot.domain.manual.enums.AgentStatus;
import tech.yummy.chatbot.service.manual.ManualSessionService;
import tech.yummy.chatbot.service.manual.queue.AssignmentService;
import tech.yummy.chatbot.utils.RedisUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 分配服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final SessionQueueDao sessionQueueDao;
    private final ManualSessionDao manualSessionDao;
    private final AgentDao agentDao;
    private final AgentSkillGroupDao agentSkillGroupDao;
    private final ManualSessionService manualSessionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssignmentResultDTO assignNext(Long skillGroupId) {
        List<SessionQueue> waiting = sessionQueueDao.selectWaitingBySkillGroup(skillGroupId, 50);
        if (CollectionUtils.isEmpty(waiting)) {
            AssignmentResultDTO result = new AssignmentResultDTO();
            result.setAssigned(false);
            result.setSkillGroupId(skillGroupId);
            result.setMessage("当前无排队会话");
            return result;
        }
        for (SessionQueue queue : waiting) {
            AssignmentResultDTO assigned = tryAssign(queue);
            if (assigned.isAssigned()) {
                return assigned;
            }
        }
        AssignmentResultDTO result = new AssignmentResultDTO();
        result.setSkillGroupId(skillGroupId);
        result.setAssigned(false);
        result.setMessage("暂无可用坐席，继续排队");
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssignmentResultDTO assignToAgent(String sessionId, Long agentId) {
        SessionQueue queue = sessionQueueDao.selectBySessionId(sessionId);
        if (queue == null || !Objects.equals(queue.getStatus(), 0)) {
            throw new BizException("当前会话不在排队中");
        }
        Agent agent = agentDao.selectById(agentId);
        if (agent == null) {
            throw new BizException("坐席不存在");
        }
        validateAgentAvailable(agent);
        manualSessionService.acceptSession(sessionId, agentId);
        AssignmentResultDTO result = new AssignmentResultDTO();
        result.setSessionId(sessionId);
        result.setAgentId(agentId);
        result.setSkillGroupId(queue.getSkillGroupId());
        result.setAssigned(true);
        result.setMessage("已按指派坐席接入");
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rebalance(Long skillGroupId) {
        AssignmentResultDTO result;
        do {
            result = assignNext(skillGroupId);
        } while (result.isAssigned());
    }

    private AssignmentResultDTO tryAssign(SessionQueue queue) {
        List<AgentCandidate> candidates = pickCandidates(queue.getSkillGroupId());
        if (CollectionUtils.isEmpty(candidates)) {
            return buildPendingResult(queue, "暂无符合条件的坐席");
        }
        AgentCandidate target = candidates.get(0);
        if (!target.available()) {
            return buildPendingResult(queue, "坐席已满负载");
        }
        manualSessionService.acceptSession(queue.getSessionId(), target.agentId);
        AssignmentResultDTO result = new AssignmentResultDTO();
        result.setSessionId(queue.getSessionId());
        result.setAgentId(target.agentId);
        result.setSkillGroupId(queue.getSkillGroupId());
        result.setAssigned(true);
        result.setMessage("自动指派成功");
        return result;
    }

    private List<AgentCandidate> pickCandidates(Long skillGroupId) {
        List<AgentSkillGroup> relations = agentSkillGroupDao.selectBySkillGroupId(skillGroupId);
        if (CollectionUtils.isEmpty(relations)) {
            return new ArrayList<>();
        }
        Set<Object> onlineAgents = RedisUtils.getRedisTemplate().opsForSet().members(ManualRedisKeys.AGENT_ONLINE);
        Comparator<AgentCandidate> comparator = Comparator
                .comparingInt(AgentCandidate::currentLoad)
                .thenComparing(Comparator.comparingInt(AgentCandidate::priorityValue).reversed())
                .thenComparing(Comparator.comparingInt(AgentCandidate::weightValue).reversed());
        return relations.stream()
                .filter(rel -> onlineAgents != null && onlineAgents.contains(rel.getAgentId()))
                .map(rel -> buildCandidate(rel, skillGroupId))
                .filter(Objects::nonNull)
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    private AgentCandidate buildCandidate(AgentSkillGroup relation, Long skillGroupId) {
        Agent agent = agentDao.selectById(relation.getAgentId());
        if (agent == null) {
            return null;
        }
        if (!Objects.equals(agent.getStatus(), AgentStatus.ONLINE.getCode())
                && !Objects.equals(agent.getStatus(), AgentStatus.BUSY.getCode())) {
            return null;
        }
        Long load = manualSessionDao.countActiveByAgent(agent.getId());
        int maxSession = agent.getMaxConcurrentSession() == null ? 5 : agent.getMaxConcurrentSession();
        return new AgentCandidate(agent.getId(), skillGroupId, relation.getPriority(), relation.getWeight(), load == null ? 0 : load.intValue(), maxSession);
    }

    private AssignmentResultDTO buildPendingResult(SessionQueue queue, String message) {
        AssignmentResultDTO result = new AssignmentResultDTO();
        result.setSessionId(queue.getSessionId());
        result.setSkillGroupId(queue.getSkillGroupId());
        result.setAssigned(false);
        result.setMessage(message);
        return result;
    }

    private void validateAgentAvailable(Agent agent) {
        if (!Objects.equals(agent.getStatus(), AgentStatus.ONLINE.getCode())
                && !Objects.equals(agent.getStatus(), AgentStatus.BUSY.getCode())) {
            throw new BizException("坐席未在线");
        }
        Long current = manualSessionDao.countActiveByAgent(agent.getId());
        int max = agent.getMaxConcurrentSession() == null ? 5 : agent.getMaxConcurrentSession();
        if (current != null && current >= max) {
            throw new BizException("坐席已达到最大会话数");
        }
    }

    private static class AgentCandidate {
        private final Long agentId;
        private final Long skillGroupId;
        private final int priority;
        private final int weight;
        private final int currentLoad;
        private final int maxLoad;

        AgentCandidate(Long agentId, Long skillGroupId, Integer priority, Integer weight, int currentLoad, int maxLoad) {
            this.agentId = agentId;
            this.skillGroupId = skillGroupId;
            this.priority = priority == null ? 0 : priority;
            this.weight = weight == null ? 0 : weight;
            this.currentLoad = currentLoad;
            this.maxLoad = maxLoad;
        }

        boolean available() {
            return currentLoad < maxLoad;
        }

        int currentLoad() {
            return currentLoad;
        }

        int priorityValue() {
            return priority;
        }

        int weightValue() {
            return weight;
        }
    }
}
