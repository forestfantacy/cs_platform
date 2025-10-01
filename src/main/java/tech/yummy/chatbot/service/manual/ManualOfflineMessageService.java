package tech.yummy.chatbot.service.manual;

import tech.yummy.chatbot.controller.dto.manual.OfflineMessageDispatchRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.OfflineMessageStoreRequestDTO;
import tech.yummy.chatbot.domain.manual.entity.MessageOffline;

import java.util.List;

/**
 * 离线消息服务
 */
public interface ManualOfflineMessageService {

    MessageOffline storeOfflineMessage(OfflineMessageStoreRequestDTO requestDTO);

    List<MessageOffline> listPending(Long agentId, Integer limit);

    List<MessageOffline> dispatchPending(OfflineMessageDispatchRequestDTO requestDTO);

    void markDelivered(Long offlineMessageId);

    void recoverOnReconnect(String sessionId, Long agentId);
}
