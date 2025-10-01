package tech.yummy.chatbot.domain.manual.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 人工坐席消息实体
 */
@Data
public class ManualMessage implements Serializable {

    private static final long serialVersionUID = -4002216936969455400L;

    private Long id;

    private String sessionId;

    private String messageId;

    private Long sequence;

    private Integer senderType;

    private String senderId;

    private String content;

    private Integer messageType;

    private Integer status;

    private Date sentTime;

    private String extraData;

    private Date createTime;

    private Date modifyTime;
}
