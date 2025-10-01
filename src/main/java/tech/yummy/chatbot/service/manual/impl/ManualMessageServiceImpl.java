package tech.yummy.chatbot.service.manual.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.yummy.chatbot.constant.manual.ManualRedisKeys;
import tech.yummy.chatbot.controller.dto.manual.MessageDTO;
import tech.yummy.chatbot.dao.manual.ManualMessageDao;
import tech.yummy.chatbot.dao.manual.ManualSessionDao;
import tech.yummy.chatbot.dao.manual.MessageOfflineDao;
import tech.yummy.chatbot.domain.manual.entity.ManualMessage;
import tech.yummy.chatbot.domain.manual.entity.ManualSession;
import tech.yummy.chatbot.domain.manual.entity.MessageOffline;
import tech.yummy.chatbot.domain.manual.enums.MessageType;
import tech.yummy.chatbot.service.manual.ManualMessageService;
import tech.yummy.chatbot.service.manual.mqtt.ManualMqttService;
import tech.yummy.chatbot.utils.RedisUtils;

import java.util.Date;
import java.util.List;

/**
 * 人工消息服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ManualMessageServiceImpl implements ManualMessageService {

    private final ManualMessageDao manualMessageDao;
    private final ManualSessionDao manualSessionDao;
    private final MessageOfflineDao messageOfflineDao;
    private final ManualMqttService manualMqttService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ManualMessage sendMessage(MessageDTO messageDTO) {
        if (messageDTO == null) {
            throw new RuntimeException("消息体不能为空");
        }
        ManualSession session = manualSessionDao.selectBySessionId(messageDTO.getSessionId());
        if (session == null) {
            throw new RuntimeException("会话不存在");
        }
        if (messageDTO.getMessageId() == null) {
            messageDTO.setMessageId(java.util.UUID.randomUUID().toString());
        }
        if (messageDTO.getSenderType() == null) {
            messageDTO.setSenderType(0);
        }
        ManualMessage existed = manualMessageDao.selectByMessageId(messageDTO.getMessageId());
        if (existed != null) {
            return existed;
        }
        Long maxSeq = manualMessageDao.selectMaxSequence(messageDTO.getSessionId());
        long nextSeq = maxSeq == null ? 1L : maxSeq + 1;
        ManualMessage message = buildMessageEntity(messageDTO, nextSeq);
        manualMessageDao.insert(message);

        session.setLastMessageTime(message.getSentTime());
        manualSessionDao.update(session);
        RedisUtils.getRedisTemplate().opsForList().rightPush(
                ManualRedisKeys.sessionMessagesKey(messageDTO.getSessionId()),
                message.getMessageId());
        RedisUtils.getRedisTemplate().opsForHash().put(
                ManualRedisKeys.sessionInfoKey(messageDTO.getSessionId()),
                "latestSequence",
                String.valueOf(nextSeq));
        manualMqttService.publishToSession(messageDTO.getSessionId(), message.getContent());
        return message;
    }

    @Override
    public List<ManualMessage> listMessages(String sessionId, Integer limit) {
        return manualMessageDao.selectBySessionId(sessionId, limit == null ? 100 : limit);
    }

    @Override
    public List<ManualMessage> searchMessages(String sessionId, String keyword, Integer limit) {
        return manualMessageDao.searchByKeyword(sessionId, keyword, limit == null ? 50 : limit);
    }

    @Override
    public List<MessageOffline> listOfflineMessages(Long agentId, Integer limit) {
        return messageOfflineDao.selectPendingByAgent(agentId, limit == null ? 50 : limit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markMessageDelivered(Long offlineMessageId) {
        messageOfflineDao.updateStatus(offlineMessageId, 1, 0);
    }

    private ManualMessage buildMessageEntity(MessageDTO dto, long sequence) {
        ManualMessage message = new ManualMessage();
        message.setSessionId(dto.getSessionId());
        message.setMessageId(dto.getMessageId());
        message.setSequence(sequence);
        message.setSenderId(dto.getSenderId());
        message.setSenderType(dto.getSenderType());
        message.setMessageType(dto.getMessageType() == null ? MessageType.TEXT.getCode() : dto.getMessageType());
        message.setContent(dto.getContent());
        message.setSentTime(dto.getSentTime() == null ? new Date() : dto.getSentTime());
        message.setExtraData(dto.getExtraData());
        message.setStatus(0);
        return message;
    }
}
