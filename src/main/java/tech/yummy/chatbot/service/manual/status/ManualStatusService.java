package tech.yummy.chatbot.service.manual.status;

import tech.yummy.chatbot.controller.dto.manual.StatusOverviewDTO;
import tech.yummy.chatbot.domain.manual.enums.AgentStatus;
import tech.yummy.chatbot.domain.manual.enums.SessionStatus;

/**
 * 状态管理服务
 */
public interface ManualStatusService {

    void updateAgentStatus(Long agentId, AgentStatus status, String reason);

    Integer getAgentStatus(Long agentId);

    void bindSession(Long agentId, String sessionId, SessionStatus status);

    void releaseSession(Long agentId, String sessionId);

    void updateSessionStatus(String sessionId, SessionStatus status);

    StatusOverviewDTO statusOverview(Long skillGroupId);
}
