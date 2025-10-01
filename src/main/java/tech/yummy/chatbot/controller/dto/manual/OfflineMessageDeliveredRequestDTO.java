package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 离线消息送达确认请求
 */
@Data
public class OfflineMessageDeliveredRequestDTO {

    @NotNull
    private Long offlineMessageId;
}
