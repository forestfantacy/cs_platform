package tech.yummy.chatbot.service.manual.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.constant.manual.ManualRedisKeys;
import tech.yummy.chatbot.controller.dto.manual.AgentDTO;
import tech.yummy.chatbot.controller.dto.manual.AgentSkillConfigDTO;
import tech.yummy.chatbot.controller.dto.manual.QueueStatusDTO;
import tech.yummy.chatbot.controller.dto.manual.SkillGroupDTO;
import tech.yummy.chatbot.dao.manual.*;
import tech.yummy.chatbot.domain.manual.entity.*;
import tech.yummy.chatbot.domain.manual.enums.AgentStatus;
import tech.yummy.chatbot.domain.manual.enums.QueueStrategy;
import tech.yummy.chatbot.service.manual.ManualAgentService;
import tech.yummy.chatbot.service.manual.status.ManualStatusService;
import tech.yummy.chatbot.utils.RedisUtils;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 坐席服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ManualAgentServiceImpl implements ManualAgentService {

    private final AgentDao agentDao;
    private final AgentSkillGroupDao agentSkillGroupDao;
    private final AgentStatusLogDao agentStatusLogDao;
    private final SkillGroupDao skillGroupDao;
    private final QueueConfigDao queueConfigDao;
    private final SessionQueueDao sessionQueueDao;
    private final AgentWorkStatsDao agentWorkStatsDao;
    private final ManualStatusService manualStatusService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long registerAgent(AgentDTO agentDTO) {
        validateAgentDTO(agentDTO);
        Agent existed = agentDao.selectByAgentCode(agentDTO.getAgentCode());
        if (existed != null) {
            throw new BizException("坐席编号已存在");
        }
        Agent entity = buildAgentEntity(agentDTO);
        agentDao.insert(entity);
        saveAgentSkillGroups(entity.getId(), agentDTO);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unregisterAgent(Long agentId) {
        Agent agent = agentDao.selectById(agentId);
        if (agent == null) {
            throw new BizException("坐席不存在");
        }
        agentSkillGroupDao.deleteByAgentId(agentId);
        agentDao.deleteById(agentId);
        manualStatusService.updateAgentStatus(agentId, AgentStatus.OFFLINE, "坐席注销");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void login(Long agentId, String operator) {
        updateStatus(agentId, AgentStatus.ONLINE, "坐席登录", operator);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logout(Long agentId, String operator) {
        updateStatus(agentId, AgentStatus.OFFLINE, "坐席登出", operator);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long agentId, AgentStatus status, String reason, String operator) {
        Agent agent = agentDao.selectById(agentId);
        if (agent == null) {
            throw new BizException("坐席不存在");
        }
        Integer previousStatus = agent.getStatus();
        Date now = new Date();
        Date lastOnline = AgentStatus.ONLINE == status ? now : agent.getLastOnlineTime();
        Date lastOffline = AgentStatus.OFFLINE == status ? now : agent.getLastOfflineTime();
        agentDao.updateStatus(agentId, status.getCode(), lastOnline, lastOffline);

        AgentStatusLog logEntry = new AgentStatusLog();
        logEntry.setAgentId(agentId);
        logEntry.setFromStatus(previousStatus);
        logEntry.setToStatus(status.getCode());
        logEntry.setChangeReason(reason);
        logEntry.setOperatorId(operator);
        logEntry.setOccurTime(now);
        agentStatusLogDao.insert(logEntry);
        manualStatusService.updateAgentStatus(agentId, status, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSkillGroups(Long agentId, AgentDTO agentDTO) {
        Agent agent = agentDao.selectById(agentId);
        if (agent == null) {
            throw new BizException("坐席不存在");
        }
        saveAgentSkillGroups(agentId, agentDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSkillGroup(SkillGroupDTO skillGroupDTO) {
        if (skillGroupDTO == null) {
            throw new BizException("技能组信息不能为空");
        }
        SkillGroup entity = new SkillGroup();
        entity.setId(skillGroupDTO.getId());
        entity.setGroupCode(skillGroupDTO.getGroupCode());
        entity.setGroupName(skillGroupDTO.getGroupName());
        entity.setDescription(skillGroupDTO.getDescription());
        entity.setRoutingStrategy(skillGroupDTO.getRoutingStrategy());
        entity.setMaxQueueSize(skillGroupDTO.getMaxQueueSize());
        entity.setMaxConcurrentSession(skillGroupDTO.getMaxConcurrentSession());
        if (entity.getId() == null) {
            skillGroupDao.insert(entity);
        } else {
            skillGroupDao.update(entity);
        }
        Long skillGroupId = entity.getId();
        if (skillGroupId == null) {
            SkillGroup latest = skillGroupDao.selectByCode(entity.getGroupCode());
            if (latest != null) {
                skillGroupId = latest.getId();
                entity.setId(skillGroupId);
            }
        }
        if (skillGroupId == null) {
            throw new BizException("技能组ID生成失败");
        }
        QueueConfig config = queueConfigDao.selectBySkillGroupId(skillGroupId);
        if (config == null) {
            config = new QueueConfig();
            config.setSkillGroupId(skillGroupId);
        }
        config.setQueueStrategy(skillGroupDTO.getRoutingStrategy() == null
                ? QueueStrategy.FIFO.getCode() : skillGroupDTO.getRoutingStrategy());
        config.setMaxQueueSize(skillGroupDTO.getMaxQueueSize());
        config.setMaxWaitSeconds(skillGroupDTO.getMaxWaitSeconds());
        config.setHighPriorityThreshold(skillGroupDTO.getHighPriorityThreshold());
        config.setVipQueueEnabled(skillGroupDTO.getVipQueueEnabled());
        if (config.getId() == null) {
            queueConfigDao.insert(config);
        } else {
            queueConfigDao.update(config);
        }
    }

    @Override
    public Agent getAgent(Long agentId) {
        return agentDao.selectById(agentId);
    }

    @Override
    public List<QueueStatusDTO> getPendingQueues(Long agentId) {
        List<AgentSkillGroup> relations = agentSkillGroupDao.selectByAgentId(agentId);
        if (CollectionUtils.isEmpty(relations)) {
            return new ArrayList<>();
        }
        List<QueueStatusDTO> result = new ArrayList<>();
        for (AgentSkillGroup relation : relations) {
            List<SessionQueue> waiting = sessionQueueDao.selectWaitingBySkillGroup(relation.getSkillGroupId(), 50);
            QueueStatusDTO dto = new QueueStatusDTO();
            dto.setSkillGroupId(relation.getSkillGroupId());
            dto.setWaitingCount(waiting.size());
            dto.setQueueStrategy(determineQueueStrategy(relation.getSkillGroupId()));
            dto.setEstimatedWaitSeconds(calculateEstimatedWait(waiting));
            dto.setOnlineAgentCount(countOnlineAgents(relation.getSkillGroupId()));
            dto.setAvailableAgentCount(dto.getOnlineAgentCount());
            result.add(dto);
        }
        return result;
    }

    @Override
    public List<Agent> listAgents() {
        return agentDao.selectAll();
    }

    @Override
    public List<AgentWorkStats> queryWorkStats(Long agentId, LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            LocalDate today = LocalDate.now();
            start = today.minusDays(7);
            end = today;
        }
        return agentWorkStatsDao.selectRange(agentId, start, end);
    }

    private void validateAgentDTO(AgentDTO agentDTO) {
        if (agentDTO == null) {
            throw new BizException("坐席信息不能为空");
        }
        if (agentDTO.getAgentCode() == null) {
            throw new BizException("坐席编号不能为空");
        }
        if (agentDTO.getAgentName() == null) {
            throw new BizException("坐席名称不能为空");
        }
    }

    private Agent buildAgentEntity(AgentDTO agentDTO) {
        Agent entity = new Agent();
        entity.setAgentCode(agentDTO.getAgentCode());
        entity.setUserId(agentDTO.getUserId());
        entity.setAgentName(agentDTO.getAgentName());
        entity.setNickName(agentDTO.getNickName());
        entity.setPhone(agentDTO.getPhone());
        entity.setEmail(agentDTO.getEmail());
        entity.setStatus(agentDTO.getStatus() == null ? AgentStatus.OFFLINE.getCode() : agentDTO.getStatus());
        entity.setMaxConcurrentSession(agentDTO.getMaxConcurrentSession());
        entity.setRemark(agentDTO.getRemark());
        entity.setLastOnlineTime(agentDTO.getLastOnlineTime());
        entity.setLastOfflineTime(agentDTO.getLastOfflineTime());
        return entity;
    }

    private void saveAgentSkillGroups(Long agentId, AgentDTO agentDTO) {
        agentSkillGroupDao.deleteByAgentId(agentId);
        List<AgentSkillConfigDTO> configs = agentDTO.getSkillGroupConfigs();
        if (CollectionUtils.isEmpty(configs) && CollectionUtils.isNotEmpty(agentDTO.getSkillGroupIds())) {
            configs = agentDTO.getSkillGroupIds().stream().map(id -> {
                AgentSkillConfigDTO dto = new AgentSkillConfigDTO();
                dto.setSkillGroupId(id);
                dto.setPriority(0);
                dto.setWeight(0);
                return dto;
            }).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(configs)) {
            return;
        }
        List<AgentSkillGroup> entities = configs.stream().map(cfg -> {
            AgentSkillGroup relation = new AgentSkillGroup();
            relation.setAgentId(agentId);
            relation.setSkillGroupId(cfg.getSkillGroupId());
            relation.setPriority(cfg.getPriority());
            relation.setWeight(cfg.getWeight());
            return relation;
        }).collect(Collectors.toList());
        agentSkillGroupDao.insertBatch(entities);
    }

    private Integer determineQueueStrategy(Long skillGroupId) {
        QueueConfig config = queueConfigDao.selectBySkillGroupId(skillGroupId);
        if (config == null || config.getQueueStrategy() == null) {
            return QueueStrategy.FIFO.getCode();
        }
        return config.getQueueStrategy();
    }

    private Integer calculateEstimatedWait(List<SessionQueue> queues) {
        if (CollectionUtils.isEmpty(queues)) {
            return 0;
        }
        SessionQueue lastQueue = queues.get(queues.size() - 1);
        if (lastQueue.getEnqueueTime() == null) {
            return 0;
        }
        long duration = System.currentTimeMillis() - lastQueue.getEnqueueTime().getTime();
        return Math.toIntExact(TimeUnit.MILLISECONDS.toSeconds(duration));
    }

    private Integer countOnlineAgents(Long skillGroupId) {
        List<Agent> onlineAgents = agentDao.selectByStatus(AgentStatus.ONLINE.getCode());
        if (CollectionUtils.isEmpty(onlineAgents)) {
            return 0;
        }
        Set<Object> redisOnline = RedisUtils.getRedisTemplate().opsForSet().members(ManualRedisKeys.AGENT_ONLINE);
        List<Long> candidateIds = onlineAgents.stream().map(Agent::getId).collect(Collectors.toList());
        if (redisOnline != null && !redisOnline.isEmpty()) {
            candidateIds = candidateIds.stream()
                    .filter(redisOnline::contains)
                    .collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(candidateIds)) {
            return 0;
        }
        int matched = 0;
        for (Long candidateId : candidateIds) {
            List<AgentSkillGroup> relations = agentSkillGroupDao.selectByAgentId(candidateId);
            boolean contains = relations.stream().anyMatch(rel -> Objects.equals(rel.getSkillGroupId(), skillGroupId));
            if (contains) {
                matched++;
            }
        }
        return matched;
    }
}
