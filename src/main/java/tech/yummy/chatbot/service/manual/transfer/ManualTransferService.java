package tech.yummy.chatbot.service.manual.transfer;

import tech.yummy.chatbot.controller.dto.manual.TransferRequestDTO;
import tech.yummy.chatbot.domain.manual.entity.SessionTransfer;

import java.util.List;

/**
 * 会话转接服务
 */
public interface ManualTransferService {

    SessionTransfer requestTransfer(TransferRequestDTO request);

    SessionTransfer confirmTransfer(Long transferId, Long operatorId);

    SessionTransfer rejectTransfer(Long transferId, Long operatorId, String reason);

    List<SessionTransfer> listTransfers(String sessionId);
}
