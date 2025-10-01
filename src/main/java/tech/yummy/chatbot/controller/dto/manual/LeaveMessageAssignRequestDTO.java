package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 留言分配请求
 */
@Data
public class LeaveMessageAssignRequestDTO {

    @NotNull
    private Long messageId;

    @NotNull
    private Long agentId;

    private String remark;
}
