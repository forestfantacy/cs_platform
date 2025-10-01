package tech.yummy.chatbot.controller.manual;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.MessageDTO;
import tech.yummy.chatbot.controller.dto.manual.SessionDTO;
import tech.yummy.chatbot.controller.dto.manual.SessionStatusUpdateDTO;
import tech.yummy.chatbot.controller.dto.manual.TransferRequestDTO;
import tech.yummy.chatbot.domain.manual.entity.ManualMessage;
import tech.yummy.chatbot.domain.manual.entity.ManualSession;
import tech.yummy.chatbot.domain.manual.enums.SessionStatus;
import tech.yummy.chatbot.service.manual.ManualMessageService;
import tech.yummy.chatbot.service.manual.ManualSessionService;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;

/**
 * 会话控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/manual/session")
@RequiredArgsConstructor
public class ManualSessionController {

    private final ManualSessionService manualSessionService;
    private final ManualMessageService manualMessageService;

    @PostMapping("/start")
    public ManualSession start(@RequestBody @Valid SessionDTO sessionDTO) {
        return manualSessionService.createSession(sessionDTO);
    }

    @GetMapping("/status")
    public ManualSession status(@RequestParam("sessionId") String sessionId) {
        return manualSessionService.getSessionDetail(sessionId);
    }

    @PostMapping("/end")
    public void end(@RequestParam("sessionId") String sessionId,
                    @RequestParam(value = "status", required = false) Integer status) {
        SessionStatus endStatus = status == null ? SessionStatus.ENDED :
                SessionStatus.fromCode(status).orElseThrow(() -> new BizException("非法状态编码"));
        manualSessionService.endSession(sessionId, endStatus);
    }

    @PostMapping("/accept")
    public void accept(@RequestParam("sessionId") String sessionId,
                       @RequestParam("agentId") Long agentId) {
        manualSessionService.acceptSession(sessionId, agentId);
    }

    @PostMapping("/status/update")
    public void updateStatus(@RequestBody @Valid SessionStatusUpdateDTO requestDTO) {
        SessionStatus status = SessionStatus.fromCode(requestDTO.getStatus())
                .orElseThrow(() -> new BizException("非法状态编码"));
        manualSessionService.updateSessionStatus(requestDTO.getSessionId(), status);
    }

    @PostMapping("/transfer")
    public void transfer(@RequestBody @Valid TransferRequestDTO requestDTO) {
        manualSessionService.transferSession(requestDTO);
    }

    @PostMapping("/message/send")
    public void sendMessage(@RequestBody @Valid MessageDTO messageDTO) {
        manualMessageService.sendMessage(messageDTO);
    }

    @GetMapping("/message/history")
    public List<ManualMessage> history(@RequestParam("sessionId") String sessionId,
                                       @RequestParam(value = "limit", required = false) Integer limit) {
        return manualMessageService.listMessages(sessionId, limit);
    }

    @GetMapping("/list")
    public List<ManualSession> list(@RequestParam("userId") String userId,
                                    @RequestParam(value = "start", required = false) Date start,
                                    @RequestParam(value = "end", required = false) Date end) {
        return manualSessionService.listUserSessions(userId, start, end);
    }
}
