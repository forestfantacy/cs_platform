package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 指定坐席接入请求
 */
@Data
public class AssignmentDirectRequestDTO {

    private String sessionId;

    private Long agentId;
}
