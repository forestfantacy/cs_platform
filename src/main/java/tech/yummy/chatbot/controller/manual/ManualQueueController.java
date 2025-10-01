package tech.yummy.chatbot.controller.manual;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.*;
import tech.yummy.chatbot.service.manual.queue.QueueService;

import javax.validation.Valid;

/**
 * 人工客服队列控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/manual/queue")
@RequiredArgsConstructor
public class ManualQueueController {

    private final QueueService queueService;

    @PostMapping("/enqueue")
    public QueueStatusDTO enqueue(@RequestBody @Valid QueueEnqueueRequestDTO request) {
        return queueService.enqueue(request);
    }

    @DeleteMapping("/cancel")
    public void cancel(@RequestBody @Valid QueueCancelRequestDTO request) {
        if (request.getSessionId() == null) {
            throw new BizException("sessionId不能为空");
        }
        queueService.cancel(request.getSessionId());
    }

    @GetMapping("/position")
    public QueuePositionResponseDTO position(@RequestParam("sessionId") String sessionId) {
        QueuePositionResponseDTO response = new QueuePositionResponseDTO();
        response.setSessionId(sessionId);
        response.setPosition(queueService.getPosition(sessionId));
        return response;
    }

    @PostMapping("/timeout/mark")
    public void markTimeout(@RequestBody(required = false) QueueTimeoutRequestDTO request) {
        Long skillGroupId = request == null ? null : request.getSkillGroupId();
        queueService.markTimeouts(skillGroupId);
    }

    @GetMapping("/status")
    public QueueStatusDTO status(@RequestParam("skillGroupId") Long skillGroupId) {
        if (skillGroupId == null) {
            throw new BizException("skillGroupId不能为空");
        }
        return queueService.getQueueStatus(skillGroupId);
    }
}
