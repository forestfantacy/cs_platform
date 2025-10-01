package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 取消排队请求
 */
@Data
public class QueueCancelRequestDTO {

    private String sessionId;
}
