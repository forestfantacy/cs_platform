package tech.yummy.chatbot.service.manual.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.LeaveMessageAssignRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.LeaveMessageCreateRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.LeaveMessageReplyRequestDTO;
import tech.yummy.chatbot.dao.manual.LeaveMessageDao;
import tech.yummy.chatbot.domain.manual.entity.LeaveMessage;
import tech.yummy.chatbot.domain.manual.enums.LeaveMessageSource;
import tech.yummy.chatbot.domain.manual.enums.LeaveMessageStatus;
import tech.yummy.chatbot.service.manual.ManualLeaveMessageService;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 留言服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ManualLeaveMessageServiceImpl implements ManualLeaveMessageService {

    private final LeaveMessageDao leaveMessageDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LeaveMessage createLeaveMessage(LeaveMessageCreateRequestDTO requestDTO) {
        validateCreate(requestDTO);
        LeaveMessage entity = new LeaveMessage();
        entity.setSessionId(requestDTO.getSessionId());
        entity.setUserId(requestDTO.getUserId());
        entity.setContact(requestDTO.getContact());
        entity.setSkillGroupId(requestDTO.getSkillGroupId());
        entity.setContent(requestDTO.getContent());
        entity.setSource(requestDTO.getSource());
        entity.setStatus(LeaveMessageStatus.PENDING.getCode());
        leaveMessageDao.insert(entity);
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LeaveMessage assignLeaveMessage(LeaveMessageAssignRequestDTO requestDTO) {
        LeaveMessage message = loadMessage(requestDTO.getMessageId());
        message.setAssignAgentId(requestDTO.getAgentId());
        message.setStatus(LeaveMessageStatus.PROCESSING.getCode());
        if (StringUtils.isNotBlank(requestDTO.getRemark())) {
            message.setRemark(requestDTO.getRemark());
        }
        leaveMessageDao.update(message);
        return message;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LeaveMessage replyLeaveMessage(LeaveMessageReplyRequestDTO requestDTO) {
        LeaveMessage message = loadMessage(requestDTO.getMessageId());
        message.setReplyAgentId(requestDTO.getAgentId());
        message.setReplyContent(requestDTO.getReplyContent());
        message.setReplyTime(new Date());
        message.setStatus(LeaveMessageStatus.COMPLETED.getCode());
        leaveMessageDao.update(message);
        return message;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeLeaveMessage(Long messageId, Long operatorId) {
        LeaveMessage message = loadMessage(messageId);
        message.setStatus(LeaveMessageStatus.COMPLETED.getCode());
        message.setReplyAgentId(operatorId);
        message.setReplyTime(new Date());
        leaveMessageDao.update(message);
    }

    @Override
    public List<LeaveMessage> listLeaveMessages(String userId, Long agentId, Integer status, Long skillGroupId) {
        return leaveMessageDao.selectByCondition(userId, agentId, status, skillGroupId);
    }

    private LeaveMessage loadMessage(Long messageId) {
        LeaveMessage message = leaveMessageDao.selectById(messageId);
        if (message == null) {
            throw new BizException("留言记录不存在");
        }
        return message;
    }

    private void validateCreate(LeaveMessageCreateRequestDTO requestDTO) {
        if (requestDTO == null) {
            throw new BizException("请求参数不能为空");
        }
        if (StringUtils.isBlank(requestDTO.getUserId())) {
            throw new BizException("用户ID不能为空");
        }
        if (StringUtils.isBlank(requestDTO.getContent())) {
            throw new BizException("留言内容不能为空");
        }
        Optional<LeaveMessageSource> sourceOpt = LeaveMessageSource.fromCode(requestDTO.getSource());
        if (!sourceOpt.isPresent()) {
            throw new BizException("非法的留言来源");
        }
    }
}
