package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 坐席技能配置
 */
@Data
public class AgentSkillConfigDTO {

    private Long skillGroupId;

    private Integer priority;

    private Integer weight;
}
