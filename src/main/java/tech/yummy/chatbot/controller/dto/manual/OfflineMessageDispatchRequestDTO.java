package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 离线消息派发请求
 */
@Data
public class OfflineMessageDispatchRequestDTO {

    @NotNull
    private Long agentId;

    private Integer limit;
}
