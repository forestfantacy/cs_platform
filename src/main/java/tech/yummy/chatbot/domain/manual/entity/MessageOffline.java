package tech.yummy.chatbot.domain.manual.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 离线消息实体
 */
@Data
public class MessageOffline implements Serializable {

    private static final long serialVersionUID = -5400982443782768060L;

    private Long id;

    private String sessionId;

    private String userId;

    private Long agentId;

    private String messageId;

    private String content;

    private Integer messageType;

    private Integer status;

    private Integer retryTimes;

    private Date nextRetryTime;

    private Date createTime;

    private Date modifyTime;
}
