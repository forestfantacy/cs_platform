package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 队列分配结果
 */
@Data
public class AssignmentResultDTO {

    private String sessionId;

    private Long agentId;

    private Long skillGroupId;

    private boolean assigned;

    private String message;
}
