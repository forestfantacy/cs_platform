package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 转接确认请求
 */
@Data
public class TransferConfirmRequestDTO {

    private Long transferId;

    private Long operatorId;
}
