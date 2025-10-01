package tech.yummy.chatbot.service.manual;

import tech.yummy.chatbot.controller.dto.manual.MessageDTO;
import tech.yummy.chatbot.domain.manual.entity.ManualMessage;
import tech.yummy.chatbot.domain.manual.entity.MessageOffline;

import java.util.List;

/**
 * 人工消息服务
 */
public interface ManualMessageService {

    ManualMessage sendMessage(MessageDTO messageDTO);

    List<ManualMessage> listMessages(String sessionId, Integer limit);

    List<ManualMessage> searchMessages(String sessionId, String keyword, Integer limit);

    List<MessageOffline> listOfflineMessages(Long agentId, Integer limit);

    void markMessageDelivered(Long offlineMessageId);
}
