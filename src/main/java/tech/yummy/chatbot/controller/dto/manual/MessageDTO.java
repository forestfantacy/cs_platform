package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

import java.util.Date;

/**
 * 人工消息传输对象
 */
@Data
public class MessageDTO {

    private String sessionId;

    private String messageId;

    private Long sequence;

    private Integer senderType;

    private String senderId;

    private Integer messageType;

    private String content;

    private Date sentTime;

    private String extraData;
}
