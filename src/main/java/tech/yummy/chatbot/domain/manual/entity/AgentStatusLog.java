package tech.yummy.chatbot.domain.manual.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 坐席状态变更日志实体
 */
@Data
public class AgentStatusLog implements Serializable {

    private static final long serialVersionUID = -7606810325728688333L;

    private Long id;

    private Long agentId;

    private Integer fromStatus;

    private Integer toStatus;

    private String changeReason;

    private String operatorId;

    private String extraData;

    private Date occurTime;

    private Date createTime;
}
