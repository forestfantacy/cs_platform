package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 状态总览信息
 */
@Data
public class StatusOverviewDTO {

    private Long skillGroupId;

    private Integer onlineAgents;

    private Integer availableAgents;

    private Integer activeSessions;

    private Integer waitingSessions;

    private Long timestamp;
}
