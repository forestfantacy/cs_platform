package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 转接拒绝请求
 */
@Data
public class TransferRejectRequestDTO {

    private Long transferId;

    private Long operatorId;

    private String reason;
}
