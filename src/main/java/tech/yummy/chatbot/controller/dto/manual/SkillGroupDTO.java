package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 技能组配置DTO
 */
@Data
public class SkillGroupDTO {

    private Long id;

    private String groupCode;

    private String groupName;

    private String description;

    private Integer routingStrategy;

    private Integer maxQueueSize;

    private Integer maxConcurrentSession;

    private Integer maxWaitSeconds;

    private Integer highPriorityThreshold;

    private Boolean vipQueueEnabled;
}
