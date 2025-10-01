package tech.yummy.chatbot.domain.manual.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 技能组配置实体
 */
@Data
public class SkillGroup implements Serializable {

    private static final long serialVersionUID = 3389213113666422860L;

    private Long id;

    private String groupCode;

    private String groupName;

    private String description;

    private Integer routingStrategy;

    private Integer maxQueueSize;

    private Integer maxConcurrentSession;

    private Date createTime;

    private Date modifyTime;
}
