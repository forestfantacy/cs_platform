package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 留言回复请求
 */
@Data
public class LeaveMessageReplyRequestDTO {

    @NotNull
    private Long messageId;

    @NotNull
    private Long agentId;

    @NotBlank
    private String replyContent;
}
