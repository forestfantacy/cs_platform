package tech.yummy.chatbot.controller.manual;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.AgentStatusUpdateDTO;
import tech.yummy.chatbot.controller.dto.manual.SessionStatusUpdateDTO;
import tech.yummy.chatbot.controller.dto.manual.StatusOverviewDTO;
import tech.yummy.chatbot.domain.manual.enums.AgentStatus;
import tech.yummy.chatbot.domain.manual.enums.SessionStatus;
import tech.yummy.chatbot.service.manual.status.ManualStatusService;

import javax.validation.Valid;

/**
 * 人工客服状态控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/manual/status")
@RequiredArgsConstructor
public class ManualStatusController {

    private final ManualStatusService manualStatusService;

    @PostMapping("/agent")
    public void updateAgentStatus(@RequestBody @Valid AgentStatusUpdateDTO request) {
        if (request.getAgentId() == null || request.getStatus() == null) {
            throw new BizException("agentId与status不能为空");
        }
        AgentStatus status = AgentStatus.fromCode(request.getStatus())
                .orElseThrow(() -> new BizException("非法的坐席状态编码"));
        manualStatusService.updateAgentStatus(request.getAgentId(), status, request.getReason());
    }

    @PostMapping("/session")
    public void updateSessionStatus(@RequestBody @Valid SessionStatusUpdateDTO request) {
        if (request.getSessionId() == null || request.getStatus() == null) {
            throw new BizException("sessionId与status不能为空");
        }
        SessionStatus status = SessionStatus.fromCode(request.getStatus())
                .orElseThrow(() -> new BizException("非法的会话状态编码"));
        manualStatusService.updateSessionStatus(request.getSessionId(), status);
    }

    @GetMapping("/overview")
    public StatusOverviewDTO overview(@RequestParam("skillGroupId") Long skillGroupId) {
        if (skillGroupId == null) {
            throw new BizException("skillGroupId不能为空");
        }
        return manualStatusService.statusOverview(skillGroupId);
    }
}
