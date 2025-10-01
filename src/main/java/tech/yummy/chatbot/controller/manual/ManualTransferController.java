package tech.yummy.chatbot.controller.manual;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.TransferConfirmRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.TransferRejectRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.TransferRequestDTO;
import tech.yummy.chatbot.domain.manual.entity.SessionTransfer;
import tech.yummy.chatbot.service.manual.transfer.ManualTransferService;

import javax.validation.Valid;
import java.util.List;

/**
 * 会话转接控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/manual/transfer")
@RequiredArgsConstructor
public class ManualTransferController {

    private final ManualTransferService manualTransferService;

    @PostMapping("/request")
    public SessionTransfer request(@RequestBody @Valid TransferRequestDTO request) {
        return manualTransferService.requestTransfer(request);
    }

    @PostMapping("/confirm")
    public SessionTransfer confirm(@RequestBody @Valid TransferConfirmRequestDTO request) {
        if (request.getTransferId() == null) {
            throw new BizException("transferId不能为空");
        }
        return manualTransferService.confirmTransfer(request.getTransferId(), request.getOperatorId());
    }

    @PostMapping("/reject")
    public SessionTransfer reject(@RequestBody @Valid TransferRejectRequestDTO request) {
        if (request.getTransferId() == null) {
            throw new BizException("transferId不能为空");
        }
        return manualTransferService.rejectTransfer(request.getTransferId(), request.getOperatorId(), request.getReason());
    }

    @GetMapping("/history")
    public List<SessionTransfer> history(@RequestParam("sessionId") String sessionId) {
        if (sessionId == null) {
            throw new BizException("sessionId不能为空");
        }
        return manualTransferService.listTransfers(sessionId);
    }
}
