package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

import java.util.Date;

/**
 * 会话信息对外传输对象
 */
@Data
public class SessionDTO {

    private String sessionId;

    private String userId;

    private Long agentId;

    private Long skillGroupId;

    private Integer status;

    private Integer queuePosition;

    private Integer priority;

    private Date startedAt;

    private Date acceptedAt;

    private Date endedAt;

    private Date lastMessageTime;
}
