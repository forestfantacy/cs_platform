package tech.yummy.chatbot.controller.manual;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.OfflineMessageDeliveredRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.OfflineMessageDispatchRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.OfflineMessageStoreRequestDTO;
import tech.yummy.chatbot.domain.manual.entity.MessageOffline;
import tech.yummy.chatbot.service.manual.ManualOfflineMessageService;

import javax.validation.Valid;
import java.util.List;

/**
 * 离线消息控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/manual/offline")
@RequiredArgsConstructor
public class ManualOfflineMessageController {

    private final ManualOfflineMessageService manualOfflineMessageService;

    @PostMapping("/store")
    public MessageOffline store(@RequestBody @Valid OfflineMessageStoreRequestDTO requestDTO) {
        return manualOfflineMessageService.storeOfflineMessage(requestDTO);
    }

    @GetMapping("/pending")
    public List<MessageOffline> pending(@RequestParam("agentId") Long agentId,
                                        @RequestParam(value = "limit", required = false) Integer limit) {
        return manualOfflineMessageService.listPending(agentId, limit);
    }

    @PostMapping("/dispatch")
    public List<MessageOffline> dispatch(@RequestBody @Valid OfflineMessageDispatchRequestDTO requestDTO) {
        return manualOfflineMessageService.dispatchPending(requestDTO);
    }

    @PostMapping("/delivered")
    public void delivered(@RequestBody @Valid OfflineMessageDeliveredRequestDTO requestDTO) {
        manualOfflineMessageService.markDelivered(requestDTO.getOfflineMessageId());
    }

    @PostMapping("/recover")
    public void recover(@RequestParam("sessionId") String sessionId,
                        @RequestParam("agentId") Long agentId) {
        if (sessionId == null) {
            throw new BizException("sessionId不能为空");
        }
        if (agentId == null) {
            throw new BizException("agentId不能为空");
        }
        manualOfflineMessageService.recoverOnReconnect(sessionId, agentId);
    }
}
