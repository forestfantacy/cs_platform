package tech.yummy.chatbot.domain.manual.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 会话评价实体
 */
@Data
public class SessionEvaluation implements Serializable {

    private static final long serialVersionUID = -1532150502588357401L;

    private Long id;

    private String sessionId;

    private String userId;

    private Long agentId;

    private Integer score;

    private String tags;

    private String comment;

    private Date submittedTime;

    private Date createTime;

    private Date modifyTime;
}
