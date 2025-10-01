package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 队列位置响应
 */
@Data
public class QueuePositionResponseDTO {

    private String sessionId;

    private int position;
}
