package tech.yummy.chatbot.service.manual;

import tech.yummy.chatbot.controller.dto.manual.LeaveMessageAssignRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.LeaveMessageCreateRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.LeaveMessageReplyRequestDTO;
import tech.yummy.chatbot.domain.manual.entity.LeaveMessage;

import java.util.List;

/**
 * 留言服务
 */
public interface ManualLeaveMessageService {

    LeaveMessage createLeaveMessage(LeaveMessageCreateRequestDTO requestDTO);

    LeaveMessage assignLeaveMessage(LeaveMessageAssignRequestDTO requestDTO);

    LeaveMessage replyLeaveMessage(LeaveMessageReplyRequestDTO requestDTO);

    void completeLeaveMessage(Long messageId, Long operatorId);

    List<LeaveMessage> listLeaveMessages(String userId, Long agentId, Integer status, Long skillGroupId);
}
