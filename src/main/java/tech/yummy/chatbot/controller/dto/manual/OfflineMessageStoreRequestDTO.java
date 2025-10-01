package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 离线消息存储请求
 */
@Data
public class OfflineMessageStoreRequestDTO {

    @NotBlank
    private String sessionId;

    @NotBlank
    private String userId;

    private Long agentId;

    private String messageId;

    @NotBlank
    private String content;

    @NotNull
    private Integer messageType;
}
