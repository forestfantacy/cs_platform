package tech.yummy.chatbot.controller.manual;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.yummy.chatbot.controller.dto.manual.MessageDTO;
import tech.yummy.chatbot.domain.manual.entity.ManualMessage;
import tech.yummy.chatbot.service.manual.ManualMessageService;

import javax.validation.Valid;
import java.util.List;

/**
 * 用户消息控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/manual/message")
@RequiredArgsConstructor
public class ManualMessageController {

    private final ManualMessageService manualMessageService;

    @PostMapping("/send")
    public ManualMessage send(@RequestBody @Valid MessageDTO messageDTO) {
        if (messageDTO.getSenderType() == null) {
            messageDTO.setSenderType(0);
        }
        return manualMessageService.sendMessage(messageDTO);
    }

    @GetMapping("/history")
    public List<ManualMessage> history(@RequestParam("sessionId") String sessionId,
                                       @RequestParam(value = "limit", required = false) Integer limit) {
        return manualMessageService.listMessages(sessionId, limit);
    }
}
