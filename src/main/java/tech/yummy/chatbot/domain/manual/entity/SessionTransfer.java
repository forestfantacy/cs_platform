package tech.yummy.chatbot.domain.manual.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 会话转接记录实体
 */
@Data
public class SessionTransfer implements Serializable {

    private static final long serialVersionUID = -7620365735843667889L;

    private Long id;

    private String sessionId;

    private Long fromAgentId;

    private Long toAgentId;

    private Long fromSkillGroupId;

    private Long toSkillGroupId;

    private Integer transferReason;

    private String transferDesc;

    private Integer transferStatus;

    private String operatorId;

    private Date createTime;

    private Date modifyTime;
}
