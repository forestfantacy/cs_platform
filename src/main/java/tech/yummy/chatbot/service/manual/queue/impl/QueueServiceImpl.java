package tech.yummy.chatbot.service.manual.queue.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.constant.manual.ManualRedisKeys;
import tech.yummy.chatbot.controller.dto.manual.LeaveMessageCreateRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.QueueEnqueueRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.QueueStatusDTO;
import tech.yummy.chatbot.dao.manual.*;
import tech.yummy.chatbot.domain.manual.entity.*;
import tech.yummy.chatbot.domain.manual.enums.LeaveMessageSource;
import tech.yummy.chatbot.domain.manual.enums.QueueStrategy;
import tech.yummy.chatbot.domain.manual.enums.SessionStatus;
import tech.yummy.chatbot.service.manual.ManualLeaveMessageService;
import tech.yummy.chatbot.service.manual.queue.QueueService;
import tech.yummy.chatbot.service.manual.status.ManualStatusService;
import tech.yummy.chatbot.utils.RedisUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 队列服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QueueServiceImpl implements QueueService {

    private final SessionQueueDao sessionQueueDao;
    private final ManualSessionDao manualSessionDao;
    private final QueueConfigDao queueConfigDao;
    private final SkillGroupDao skillGroupDao;
    private final AgentSkillGroupDao agentSkillGroupDao;
    @Lazy
    private final ManualStatusService manualStatusService;
    @Lazy
    private final ManualLeaveMessageService manualLeaveMessageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public QueueStatusDTO enqueue(QueueEnqueueRequestDTO request) {
        validateRequest(request);
        ManualSession session = manualSessionDao.selectBySessionId(request.getSessionId());
        if (session == null) {
            throw new BizException("会话不存在，无法入队");
        }
        SkillGroup skillGroup = skillGroupDao.selectById(request.getSkillGroupId());
        if (skillGroup == null) {
            throw new BizException("技能组不存在");
        }
        QueueConfig queueConfig = queueConfigDao.selectBySkillGroupId(request.getSkillGroupId());
        int finalPriority = resolvePriority(request, queueConfig);

        SessionQueue queue = sessionQueueDao.selectBySessionId(request.getSessionId());
        Date now = new Date();
        Date timeout = resolveTimeout(now, queueConfig);
        if (queue == null) {
            queue = new SessionQueue();
            queue.setSessionId(request.getSessionId());
            queue.setUserId(request.getUserId());
            queue.setSkillGroupId(request.getSkillGroupId());
            queue.setPriority(finalPriority);
            queue.setStatus(0);
            queue.setEnqueueTime(now);
            queue.setTimeoutTime(timeout);
            sessionQueueDao.insert(queue);
        } else {
            queue.setSkillGroupId(request.getSkillGroupId());
            queue.setPriority(finalPriority);
            queue.setStatus(0);
            queue.setEnqueueTime(now);
            queue.setTimeoutTime(timeout);
            sessionQueueDao.update(queue);
        }

        session.setSkillGroupId(request.getSkillGroupId());
        session.setPriority(finalPriority);
        session.setStatus(SessionStatus.QUEUING.getCode());
        manualSessionDao.update(session);
        manualStatusService.updateSessionStatus(session.getSessionId(), SessionStatus.QUEUING);

        String queueKey = ManualRedisKeys.waitingQueueKey(request.getSkillGroupId());
        RedisUtils.getRedisTemplate().opsForList().remove(queueKey, 0, request.getSessionId());
        RedisUtils.getRedisTemplate().opsForList().rightPush(queueKey, request.getSessionId());
        updateQueueMetrics(request.getSkillGroupId());
        return getQueueStatus(request.getSkillGroupId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(String sessionId) {
        SessionQueue queue = sessionQueueDao.selectBySessionId(sessionId);
        if (queue == null) {
            return;
        }
        sessionQueueDao.updateStatus(sessionId, 2);
        manualSessionDao.updateStatus(sessionId, SessionStatus.CANCELLED.getCode(), null, null);
        manualStatusService.updateSessionStatus(sessionId, SessionStatus.CANCELLED);
        RedisUtils.getRedisTemplate().opsForList().remove(ManualRedisKeys.waitingQueueKey(queue.getSkillGroupId()), 0, sessionId);
        updateQueueMetrics(queue.getSkillGroupId());
    }

    @Override
    public int getPosition(String sessionId) {
        SessionQueue queue = sessionQueueDao.selectBySessionId(sessionId);
        if (queue == null) {
            return -1;
        }
        String key = ManualRedisKeys.waitingQueueKey(queue.getSkillGroupId());
        List<Object> entries = RedisUtils.getRedisTemplate().opsForList().range(key, 0, -1);
        if (CollectionUtils.isEmpty(entries)) {
            entries = Optional.ofNullable(sessionQueueDao.selectWaitingBySkillGroup(queue.getSkillGroupId(), null))
                    .orElse(Collections.emptyList())
                    .stream()
                    .map(SessionQueue::getSessionId)
                    .collect(Collectors.toList());
        }
        for (int i = 0; i < entries.size(); i++) {
            Object item = entries.get(i);
            if (Objects.equals(item, sessionId)) {
                return i + 1;
            }
        }
        return -1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markTimeouts(Long skillGroupId) {
        Date now = new Date();
        List<SessionQueue> timeoutQueues = sessionQueueDao.selectTimeoutQueues(skillGroupId, now);
        if (CollectionUtils.isEmpty(timeoutQueues)) {
            return;
        }
        timeoutQueues.forEach(queue -> {
            sessionQueueDao.updateStatus(queue.getSessionId(), 3);
            manualSessionDao.updateStatus(queue.getSessionId(), SessionStatus.CANCELLED.getCode(), null, now);
            manualStatusService.updateSessionStatus(queue.getSessionId(), SessionStatus.CANCELLED);
            RedisUtils.getRedisTemplate().opsForList().remove(
                    ManualRedisKeys.waitingQueueKey(queue.getSkillGroupId()),
                    0,
                    queue.getSessionId());
            createLeaveMessageOnTimeout(queue);
        });
        if (skillGroupId != null) {
            updateQueueMetrics(skillGroupId);
        } else {
            timeoutQueues.stream()
                    .map(SessionQueue::getSkillGroupId)
                    .distinct()
                    .forEach(this::updateQueueMetrics);
        }
    }

    @Override
    public QueueStatusDTO getQueueStatus(Long skillGroupId) {
        QueueStatusDTO dto = new QueueStatusDTO();
        dto.setSkillGroupId(skillGroupId);
        String queueKey = ManualRedisKeys.waitingQueueKey(skillGroupId);
        Long waitingSize = RedisUtils.getRedisTemplate().opsForList().size(queueKey);
        if (waitingSize == null) {
            waitingSize = 0L;
        }
        dto.setWaitingCount(waitingSize.intValue());
        dto.setEstimatedWaitSeconds(estimateWaitSeconds(skillGroupId));

        QueueConfig config = queueConfigDao.selectBySkillGroupId(skillGroupId);
        dto.setQueueStrategy(config == null ? QueueStrategy.FIFO.getCode() : config.getQueueStrategy());

        Long online = RedisUtils.getRedisTemplate().opsForSet().size(ManualRedisKeys.AGENT_ONLINE);
        dto.setOnlineAgentCount(online == null ? 0 : online.intValue());
        dto.setAvailableAgentCount(calculateAvailableAgents(skillGroupId));
        return dto;
    }

    @Override
    public List<QueueStatusDTO> listAllQueueStatus() {
        List<SkillGroup> groups = skillGroupDao.selectAll();
        List<QueueStatusDTO> result = new ArrayList<>();
        for (SkillGroup group : groups) {
            result.add(getQueueStatus(group.getId()));
        }
        return result;
    }

    private int estimateWaitSeconds(Long skillGroupId) {
        List<SessionQueue> waiting = sessionQueueDao.selectWaitingBySkillGroup(skillGroupId, 1);
        if (CollectionUtils.isEmpty(waiting)) {
            return 0;
        }
        SessionQueue head = waiting.get(0);
        if (head.getEnqueueTime() == null) {
            return 0;
        }
        long duration = Duration.between(head.getEnqueueTime().toInstant(), Instant.now()).getSeconds();
        return (int) Math.max(duration, 0);
    }

    private void updateQueueMetrics(Long skillGroupId) {
        String queueKey = ManualRedisKeys.waitingQueueKey(skillGroupId);
        Long size = RedisUtils.getRedisTemplate().opsForList().size(queueKey);
        if (size == null) {
            size = 0L;
        }
        RedisUtils.getRedisTemplate().opsForHash().put(
                ManualRedisKeys.queueStatsKey(skillGroupId),
                "waitingCount",
                String.valueOf(size));
        RedisUtils.getRedisTemplate().opsForHash().put(
                ManualRedisKeys.queueStatsKey(skillGroupId),
                "updatedAt",
                String.valueOf(System.currentTimeMillis()));
    }

    private int calculateAvailableAgents(Long skillGroupId) {
        List<AgentSkillGroup> relations = agentSkillGroupDao.selectBySkillGroupId(skillGroupId);
        if (CollectionUtils.isEmpty(relations)) {
            return 0;
        }
        java.util.Set<Object> onlineAgents = RedisUtils.getRedisTemplate().opsForSet().members(ManualRedisKeys.AGENT_ONLINE);
        if (CollectionUtils.isEmpty(onlineAgents)) {
            return 0;
        }
        long count = relations.stream()
                .map(AgentSkillGroup::getAgentId)
                .filter(onlineAgents::contains)
                .count();
        return (int) count;
    }

    private void validateRequest(QueueEnqueueRequestDTO request) {
        if (request == null || request.getSessionId() == null) {
            throw new BizException("会话信息不能为空");
        }
        if (request.getUserId() == null) {
            throw new BizException("用户信息不能为空");
        }
        if (request.getSkillGroupId() == null) {
            throw new BizException("技能组不能为空");
        }
    }

    private int resolvePriority(QueueEnqueueRequestDTO request, QueueConfig config) {
        int priority = request.getPriority() == null ? 0 : request.getPriority();
        boolean vipEnabled = config != null && Boolean.TRUE.equals(config.getVipQueueEnabled());
        if (Boolean.TRUE.equals(request.getVip()) && vipEnabled) {
            priority += 1000;
        }
        if (config != null && Objects.equals(config.getQueueStrategy(), QueueStrategy.PRIORITY.getCode())) {
            priority += 10;
        }
        return priority;
    }

    private Date resolveTimeout(Date now, QueueConfig config) {
        if (config == null || config.getMaxWaitSeconds() == null) {
            return null;
        }
        return new Date(now.getTime() + TimeUnit.SECONDS.toMillis(config.getMaxWaitSeconds()));
    }

    private void createLeaveMessageOnTimeout(SessionQueue queue) {
        if (manualLeaveMessageService == null) {
            return;
        }
        LeaveMessageCreateRequestDTO requestDTO = new LeaveMessageCreateRequestDTO();
        requestDTO.setSessionId(queue.getSessionId());
        requestDTO.setUserId(queue.getUserId());
        requestDTO.setContent("排队超时自动留言");
        requestDTO.setSkillGroupId(queue.getSkillGroupId());
        requestDTO.setSource(LeaveMessageSource.QUEUE_TIMEOUT.getCode());
        try {
            manualLeaveMessageService.createLeaveMessage(requestDTO);
        } catch (Exception ex) {
            log.warn("Failed to create leave message for queue {}", queue.getSessionId(), ex);
        }
    }
}
