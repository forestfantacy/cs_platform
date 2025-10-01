package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 坐席登录请求
 */
@Data
public class AgentLoginRequestDTO {

    @NotNull
    private Long agentId;

    private String operator;
}
