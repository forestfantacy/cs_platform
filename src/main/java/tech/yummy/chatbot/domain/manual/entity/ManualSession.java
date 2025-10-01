package tech.yummy.chatbot.domain.manual.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 人工会话实体
 */
@Data
public class ManualSession implements Serializable {

    private static final long serialVersionUID = 8153497343271466675L;

    private Long id;

    private String sessionId;

    private String userId;

    private Long agentId;

    private Long skillGroupId;

    private Long queueId;

    private Integer status;

    private Integer priority;

    private Integer queuePosition;

    private Date startedAt;

    private Date acceptedAt;

    private Date endedAt;

    private Date lastMessageTime;

    private String remark;

    private Date createTime;

    private Date modifyTime;
}
