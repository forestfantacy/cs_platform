package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 会话状态更新请求
 */
@Data
public class SessionStatusUpdateDTO {

    private String sessionId;

    private Integer status;
}
