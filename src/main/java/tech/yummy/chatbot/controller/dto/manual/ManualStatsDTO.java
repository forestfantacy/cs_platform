package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 管理端统计数据
 */
@Data
public class ManualStatsDTO {

    private int totalAgents;

    private int onlineAgents;

    private long activeSessions;

    private long waitingSessions;
}
