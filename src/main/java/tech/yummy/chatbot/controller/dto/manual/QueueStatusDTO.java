package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 队列状态传输对象
 */
@Data
public class QueueStatusDTO {

    private Long skillGroupId;

    private Integer waitingCount;

    private Integer estimatedWaitSeconds;

    private Integer queueStrategy;

    private Integer onlineAgentCount;

    private Integer availableAgentCount;
}
