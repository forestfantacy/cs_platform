package tech.yummy.chatbot.controller.manual;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.AssignmentDirectRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.AssignmentNextRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.AssignmentResultDTO;
import tech.yummy.chatbot.service.manual.queue.AssignmentService;

import javax.validation.Valid;

/**
 * 人工客服队列分配控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/manual/assignment")
@RequiredArgsConstructor
public class ManualAssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping("/next")
    public AssignmentResultDTO assignNext(@RequestBody @Valid AssignmentNextRequestDTO request) {
        if (request.getSkillGroupId() == null) {
            throw new BizException("skillGroupId不能为空");
        }
        return assignmentService.assignNext(request.getSkillGroupId());
    }

    @PostMapping("/direct")
    public AssignmentResultDTO assignToAgent(@RequestBody @Valid AssignmentDirectRequestDTO request) {
        if (request.getSessionId() == null || request.getAgentId() == null) {
            throw new BizException("sessionId与agentId不能为空");
        }
        return assignmentService.assignToAgent(request.getSessionId(), request.getAgentId());
    }

    @PostMapping("/rebalance")
    public void rebalance(@RequestBody @Valid AssignmentNextRequestDTO request) {
        if (request.getSkillGroupId() == null) {
            throw new BizException("skillGroupId不能为空");
        }
        assignmentService.rebalance(request.getSkillGroupId());
    }
}
