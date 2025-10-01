package tech.yummy.chatbot.service.manual.status.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import tech.yummy.chatbot.constant.manual.ManualRedisKeys;
import tech.yummy.chatbot.controller.dto.manual.QueueStatusDTO;
import tech.yummy.chatbot.controller.dto.manual.StatusOverviewDTO;
import tech.yummy.chatbot.domain.manual.enums.AgentStatus;
import tech.yummy.chatbot.domain.manual.enums.SessionStatus;
import tech.yummy.chatbot.service.manual.queue.QueueService;
import tech.yummy.chatbot.service.manual.status.ManualStatusService;
import tech.yummy.chatbot.utils.RedisUtils;

import java.util.Set;

/**
 * 状态管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ManualStatusServiceImpl implements ManualStatusService {

    private final ObjectProvider<QueueService> queueServiceProvider;

    @Override
    public void updateAgentStatus(Long agentId, AgentStatus status, String reason) {
        if (agentId == null || status == null) {
            return;
        }
        String key = ManualRedisKeys.agentStatusKey(agentId);
        RedisUtils.getRedisTemplate().opsForHash().put(key, "status", String.valueOf(status.getCode()));
        RedisUtils.getRedisTemplate().opsForHash().put(key, "updatedAt", String.valueOf(System.currentTimeMillis()));
        if (StringUtils.isNotBlank(reason)) {
            RedisUtils.getRedisTemplate().opsForHash().put(key, "reason", reason);
        }
        if (AgentStatus.ONLINE == status || AgentStatus.BUSY == status) {
            RedisUtils.getRedisTemplate().opsForSet().add(ManualRedisKeys.AGENT_ONLINE, agentId);
        } else {
            RedisUtils.getRedisTemplate().opsForSet().remove(ManualRedisKeys.AGENT_ONLINE, agentId);
        }
    }

    @Override
    public Integer getAgentStatus(Long agentId) {
        if (agentId == null) {
            return null;
        }
        Object value = RedisUtils.getRedisTemplate().opsForHash().get(ManualRedisKeys.agentStatusKey(agentId), "status");
        if (value == null) {
            return null;
        }
        return Integer.valueOf(value.toString());
    }

    @Override
    public void bindSession(Long agentId, String sessionId, SessionStatus status) {
        if (agentId == null || sessionId == null) {
            return;
        }
        RedisUtils.getRedisTemplate().opsForHash().put(
                ManualRedisKeys.agentSessionKey(agentId),
                sessionId,
                status == null ? String.valueOf(SessionStatus.IN_PROGRESS.getCode()) : String.valueOf(status.getCode()));
        updateSessionStatus(sessionId, status == null ? SessionStatus.IN_PROGRESS : status);
    }

    @Override
    public void releaseSession(Long agentId, String sessionId) {
        if (agentId == null || sessionId == null) {
            return;
        }
        RedisUtils.getRedisTemplate().opsForHash().delete(ManualRedisKeys.agentSessionKey(agentId), sessionId);
        Long remaining = RedisUtils.getRedisTemplate().opsForHash().size(ManualRedisKeys.agentSessionKey(agentId));
        if (remaining == null || remaining == 0) {
            updateAgentStatus(agentId, AgentStatus.ONLINE, "会话结束自动恢复");
        }
    }

    @Override
    public void updateSessionStatus(String sessionId, SessionStatus status) {
        if (sessionId == null || status == null) {
            return;
        }
        RedisUtils.getRedisTemplate().opsForHash().put(
                ManualRedisKeys.sessionInfoKey(sessionId),
                "status",
                String.valueOf(status.getCode()));
    }

    @Override
    public StatusOverviewDTO statusOverview(Long skillGroupId) {
        QueueService queueService = queueServiceProvider.getIfAvailable();
        QueueStatusDTO queueStatus = queueService == null ? buildEmptyQueueStatus(skillGroupId)
                : queueService.getQueueStatus(skillGroupId);
        Set<Object> online = RedisUtils.getRedisTemplate().opsForSet().members(ManualRedisKeys.AGENT_ONLINE);
        int activeSessions = 0;
        if (online != null) {
            for (Object agentId : online) {
                Long size = RedisUtils.getRedisTemplate().opsForHash().size(ManualRedisKeys.agentSessionKey(Long.valueOf(agentId.toString())));
                activeSessions += size == null ? 0 : size.intValue();
            }
        }
        StatusOverviewDTO dto = new StatusOverviewDTO();
        dto.setSkillGroupId(skillGroupId);
        dto.setOnlineAgents(queueStatus.getOnlineAgentCount());
        dto.setAvailableAgents(queueStatus.getAvailableAgentCount());
        dto.setActiveSessions(activeSessions);
        dto.setWaitingSessions(queueStatus.getWaitingCount());
        dto.setTimestamp(System.currentTimeMillis());
        return dto;
    }

    private QueueStatusDTO buildEmptyQueueStatus(Long skillGroupId) {
        QueueStatusDTO dto = new QueueStatusDTO();
        dto.setSkillGroupId(skillGroupId);
        dto.setAvailableAgentCount(0);
        dto.setOnlineAgentCount(0);
        dto.setWaitingCount(0);
        dto.setEstimatedWaitSeconds(0);
        dto.setQueueStrategy(null);
        return dto;
    }
}
