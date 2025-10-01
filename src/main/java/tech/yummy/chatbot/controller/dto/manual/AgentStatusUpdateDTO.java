package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 坐席状态更新请求
 */
@Data
public class AgentStatusUpdateDTO {

    private Long agentId;

    private Integer status;

    private String reason;
}
