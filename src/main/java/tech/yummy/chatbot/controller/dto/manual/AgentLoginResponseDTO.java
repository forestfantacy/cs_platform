package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;
import tech.yummy.chatbot.domain.manual.entity.Agent;

/**
 * 坐席登录响应
 */
@Data
public class AgentLoginResponseDTO {

    private String token;

    private Agent agent;
}
