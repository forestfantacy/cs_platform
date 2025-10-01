package tech.yummy.chatbot.controller.manual;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.LeaveMessageAssignRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.LeaveMessageCreateRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.LeaveMessageReplyRequestDTO;
import tech.yummy.chatbot.domain.manual.entity.LeaveMessage;
import tech.yummy.chatbot.service.manual.ManualLeaveMessageService;

import javax.validation.Valid;
import java.util.List;

/**
 * 留言控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/manual/leave")
@RequiredArgsConstructor
public class ManualLeaveMessageController {

    private final ManualLeaveMessageService manualLeaveMessageService;

    @PostMapping("/create")
    public LeaveMessage create(@RequestBody @Valid LeaveMessageCreateRequestDTO requestDTO) {
        return manualLeaveMessageService.createLeaveMessage(requestDTO);
    }

    @PostMapping("/assign")
    public LeaveMessage assign(@RequestBody @Valid LeaveMessageAssignRequestDTO requestDTO) {
        return manualLeaveMessageService.assignLeaveMessage(requestDTO);
    }

    @PostMapping("/reply")
    public LeaveMessage reply(@RequestBody @Valid LeaveMessageReplyRequestDTO requestDTO) {
        return manualLeaveMessageService.replyLeaveMessage(requestDTO);
    }

    @PostMapping("/complete")
    public void complete(@RequestParam("messageId") Long messageId,
                         @RequestParam(value = "operatorId", required = false) Long operatorId) {
        if (messageId == null) {
            throw new BizException("messageId不能为空");
        }
        manualLeaveMessageService.completeLeaveMessage(messageId, operatorId);
    }

    @GetMapping("/list")
    public List<LeaveMessage> list(@RequestParam(value = "userId", required = false) String userId,
                                   @RequestParam(value = "agentId", required = false) Long agentId,
                                   @RequestParam(value = "status", required = false) Integer status,
                                   @RequestParam(value = "skillGroupId", required = false) Long skillGroupId) {
        return manualLeaveMessageService.listLeaveMessages(userId, agentId, status, skillGroupId);
    }
}
