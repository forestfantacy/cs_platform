package tech.yummy.chatbot.service.manual.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.MessageDTO;
import tech.yummy.chatbot.controller.dto.manual.OfflineMessageDispatchRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.OfflineMessageStoreRequestDTO;
import tech.yummy.chatbot.dao.manual.ManualMessageDao;
import tech.yummy.chatbot.dao.manual.MessageOfflineDao;
import tech.yummy.chatbot.domain.manual.entity.MessageOffline;
import tech.yummy.chatbot.service.manual.ManualMessageService;
import tech.yummy.chatbot.service.manual.ManualOfflineMessageService;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 离线消息服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ManualOfflineMessageServiceImpl implements ManualOfflineMessageService {

    private final MessageOfflineDao messageOfflineDao;
    private final ManualMessageService manualMessageService;
    private final ManualMessageDao manualMessageDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MessageOffline storeOfflineMessage(OfflineMessageStoreRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new BizException("请求参数不能为空");
        }
        MessageOffline offline = new MessageOffline();
        offline.setSessionId(requestDTO.getSessionId());
        offline.setUserId(requestDTO.getUserId());
        offline.setAgentId(requestDTO.getAgentId());
        offline.setMessageId(StringUtils.isBlank(requestDTO.getMessageId()) ? UUID.randomUUID().toString() : requestDTO.getMessageId());
        offline.setContent(requestDTO.getContent());
        offline.setMessageType(requestDTO.getMessageType());
        offline.setStatus(0);
        offline.setRetryTimes(0);
        offline.setNextRetryTime(new Date());
        messageOfflineDao.insert(offline);
        return offline;
    }

    @Override
    public List<MessageOffline> listPending(Long agentId, Integer limit) {
        return messageOfflineDao.selectPendingByAgent(agentId, normalizeLimit(limit));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<MessageOffline> dispatchPending(OfflineMessageDispatchRequestDTO requestDTO) {
        List<MessageOffline> pending = messageOfflineDao.selectPendingByAgent(requestDTO.getAgentId(), normalizeLimit(requestDTO.getLimit()));
        List<MessageOffline> dispatched = new ArrayList<>();
        for (MessageOffline offline : pending) {
            if (offline.getMessageId() != null && manualMessageDao.selectByMessageId(offline.getMessageId()) != null) {
                messageOfflineDao.updateStatus(offline.getId(), 1, offline.getRetryTimes());
                dispatched.add(offline);
                continue;
            }
            MessageDTO messageDTO = new MessageDTO();
            messageDTO.setSessionId(offline.getSessionId());
            messageDTO.setMessageId(offline.getMessageId());
            messageDTO.setSenderId(offline.getAgentId() == null ? offline.getUserId() : String.valueOf(offline.getAgentId()));
            messageDTO.setSenderType(offline.getAgentId() == null ? 0 : 1);
            messageDTO.setMessageType(offline.getMessageType());
            messageDTO.setContent(offline.getContent());
            messageDTO.setSentTime(new Date());
            manualMessageService.sendMessage(messageDTO);
            messageOfflineDao.updateStatus(offline.getId(), 1, offline.getRetryTimes());
            dispatched.add(offline);
        }
        return dispatched;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markDelivered(Long offlineMessageId) {
        if (offlineMessageId == null) {
            throw new BizException("离线消息ID不能为空");
        }
        messageOfflineDao.updateStatus(offlineMessageId, 1, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recoverOnReconnect(String sessionId, Long agentId) {
        List<MessageOffline> pending = messageOfflineDao.selectBySession(sessionId, 0);
        if (pending.isEmpty()) {
            return;
        }
        for (MessageOffline offline : pending) {
            Long targetAgentId = offline.getAgentId() != null ? offline.getAgentId() : agentId;
            if (targetAgentId == null) {
                log.warn("Skip offline message {} due to missing agentId", offline.getId());
                continue;
            }
            OfflineMessageDispatchRequestDTO requestDTO = new OfflineMessageDispatchRequestDTO();
            requestDTO.setAgentId(targetAgentId);
            requestDTO.setLimit(1);
            dispatchPending(requestDTO);
        }
    }

    private int normalizeLimit(Integer limit) {
        return limit == null || limit <= 0 ? 50 : limit;
    }
}
