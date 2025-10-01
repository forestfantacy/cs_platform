package tech.yummy.chatbot.domain.manual.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 留言实体
 */
@Data
public class LeaveMessage implements Serializable {

    private static final long serialVersionUID = -1438294038457891000L;

    private Long id;

    private String sessionId;

    private String userId;

    private String contact;

    private Long skillGroupId;

    private String content;

    private Integer source;

    private Integer status;

    private Long assignAgentId;

    private Long replyAgentId;

    private String replyContent;

    private Date replyTime;

    private String remark;

    private Date createTime;

    private Date modifyTime;
}
