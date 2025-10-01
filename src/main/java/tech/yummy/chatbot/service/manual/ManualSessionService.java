package tech.yummy.chatbot.service.manual;

import tech.yummy.chatbot.controller.dto.manual.SessionDTO;
import tech.yummy.chatbot.controller.dto.manual.TransferRequestDTO;
import tech.yummy.chatbot.domain.manual.entity.ManualMessage;
import tech.yummy.chatbot.domain.manual.entity.ManualSession;
import tech.yummy.chatbot.domain.manual.entity.SessionTransfer;
import tech.yummy.chatbot.domain.manual.enums.SessionStatus;

import java.util.Date;
import java.util.List;

/**
 * 人工会话服务
 */
public interface ManualSessionService {

    ManualSession createSession(SessionDTO sessionDTO);

    void acceptSession(String sessionId, Long agentId);

    void updateSessionStatus(String sessionId, SessionStatus status);

    void endSession(String sessionId, SessionStatus endStatus);

    ManualSession getSessionDetail(String sessionId);

    List<ManualSession> listUserSessions(String userId, Date startTime, Date endTime);

    List<ManualMessage> listSessionMessages(String sessionId, Integer limit);

    List<String> listParticipants(String sessionId);

    SessionTransfer transferSession(TransferRequestDTO requestDTO);

    List<ManualSession> listAgentSessions(Long agentId);
}
