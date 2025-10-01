package tech.yummy.chatbot.controller.manual;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.*;
import tech.yummy.chatbot.domain.manual.entity.Agent;
import tech.yummy.chatbot.domain.manual.entity.ManualSession;
import tech.yummy.chatbot.domain.manual.enums.AgentStatus;
import tech.yummy.chatbot.domain.manual.enums.SessionStatus;
import tech.yummy.chatbot.service.manual.ManualAgentService;
import tech.yummy.chatbot.service.manual.ManualMessageService;
import tech.yummy.chatbot.service.manual.ManualSessionService;
import tech.yummy.chatbot.service.manual.auth.ManualAuthService;
import tech.yummy.chatbot.service.manual.status.ManualStatusService;
import tech.yummy.chatbot.service.manual.transfer.ManualTransferService;

import javax.validation.Valid;
import java.util.List;

/**
 * 坐席管理控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class ManualAgentController {

    private final ManualAgentService manualAgentService;
    private final ManualStatusService manualStatusService;
    private final ManualSessionService manualSessionService;
    private final ManualMessageService manualMessageService;
    private final ManualTransferService manualTransferService;
    private final ManualAuthService manualAuthService;

    @PostMapping("/register")
    public Agent register(@RequestBody @Valid AgentDTO agentDTO) {
        Long agentId = manualAgentService.registerAgent(agentDTO);
        return manualAgentService.getAgent(agentId);
    }

    @PostMapping("/unregister")
    public void unregister(@RequestParam("agentId") Long agentId) {
        manualAgentService.unregisterAgent(agentId);
    }

    @PostMapping("/login")
    public AgentLoginResponseDTO login(@RequestBody @Valid AgentLoginRequestDTO request) {
        manualAgentService.login(request.getAgentId(), request.getOperator());
        String token = manualAuthService.issueAgentToken(request.getAgentId());
        AgentLoginResponseDTO responseDTO = new AgentLoginResponseDTO();
        responseDTO.setToken(token);
        responseDTO.setAgent(manualAgentService.getAgent(request.getAgentId()));
        return responseDTO;
    }

    @PostMapping("/logout")
    public void logout(@RequestHeader("X-Agent-Token") String token,
                       @RequestParam(value = "operator", required = false) String operator) {
        Long agentId = manualAuthService.validateAgentToken(token);
        manualAgentService.logout(agentId, operator);
        manualAuthService.invalidateAgentToken(token);
    }

    @PostMapping("/status")
    public void updateStatus(@RequestHeader("X-Agent-Token") String token,
                             @RequestBody @Valid AgentStatusUpdateDTO requestDTO) {
        Long agentId = manualAuthService.validateAgentToken(token);
        if (requestDTO.getAgentId() == null) {
            requestDTO.setAgentId(agentId);
        }
        if (!agentId.equals(requestDTO.getAgentId())) {
            throw new BizException("token 与坐席ID不匹配");
        }
        if (requestDTO.getStatus() == null) {
            throw new BizException("status不能为空");
        }
        AgentStatus status = AgentStatus.fromCode(requestDTO.getStatus())
                .orElseThrow(() -> new BizException("非法状态编码"));
        manualAgentService.updateStatus(requestDTO.getAgentId(), status, requestDTO.getReason(), null);
        manualStatusService.updateAgentStatus(requestDTO.getAgentId(), status, requestDTO.getReason());
    }

    @GetMapping("/detail")
    public Agent detail(@RequestHeader("X-Agent-Token") String token) {
        Long agentId = manualAuthService.validateAgentToken(token);
        return manualAgentService.getAgent(agentId);
    }

    @PostMapping("/skill-groups")
    public void updateSkillGroups(@RequestHeader("X-Agent-Token") String token,
                                  @RequestBody @Valid AgentDTO agentDTO) {
        Long agentId = manualAuthService.validateAgentToken(token);
        manualAgentService.updateSkillGroups(agentId, agentDTO);
    }

    @GetMapping("/queues")
    public List<QueueStatusDTO> queues(@RequestHeader("X-Agent-Token") String token) {
        Long agentId = manualAuthService.validateAgentToken(token);
        return manualAgentService.getPendingQueues(agentId);
    }

    @GetMapping("/sessions")
    public List<ManualSession> sessions(@RequestHeader("X-Agent-Token") String token) {
        Long agentId = manualAuthService.validateAgentToken(token);
        return manualSessionService.listAgentSessions(agentId);
    }

    @PostMapping("/session/accept")
    public void acceptSession(@RequestHeader("X-Agent-Token") String token,
                              @RequestParam("sessionId") String sessionId) {
        Long agentId = manualAuthService.validateAgentToken(token);
        manualSessionService.acceptSession(sessionId, agentId);
    }

    @PostMapping("/session/close")
    public void closeSession(@RequestHeader("X-Agent-Token") String token,
                             @RequestParam("sessionId") String sessionId,
                             @RequestParam(value = "status", required = false) Integer status) {
        manualAuthService.validateAgentToken(token);
        SessionStatus endStatus = status == null ? SessionStatus.ENDED :
                SessionStatus.fromCode(status).orElseThrow(() -> new BizException("非法状态编码"));
        manualSessionService.endSession(sessionId, endStatus);
    }

    @PostMapping("/message/send")
    public void sendMessage(@RequestHeader("X-Agent-Token") String token,
                            @RequestBody @Valid MessageDTO messageDTO) {
        Long agentId = manualAuthService.validateAgentToken(token);
        messageDTO.setSenderType(1);
        messageDTO.setSenderId(String.valueOf(agentId));
        manualMessageService.sendMessage(messageDTO);
    }

    @PostMapping("/session/transfer")
    public void transferSession(@RequestHeader("X-Agent-Token") String token,
                                @RequestBody @Valid TransferRequestDTO requestDTO) {
        Long agentId = manualAuthService.validateAgentToken(token);
        requestDTO.setFromAgentId(agentId);
        manualTransferService.requestTransfer(requestDTO);
    }

}
