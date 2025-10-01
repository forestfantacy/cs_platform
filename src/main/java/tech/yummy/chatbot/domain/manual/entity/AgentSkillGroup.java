package tech.yummy.chatbot.domain.manual.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 坐席与技能组关联实体
 */
@Data
public class AgentSkillGroup implements Serializable {

    private static final long serialVersionUID = -1294685526811553534L;

    private Long id;

    private Long agentId;

    private Long skillGroupId;

    private Integer priority;

    private Integer weight;

    private Date createTime;

    private Date modifyTime;
}
