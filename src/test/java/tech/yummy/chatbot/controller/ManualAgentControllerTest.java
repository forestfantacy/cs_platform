package tech.yummy.chatbot.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import tech.yummy.chatbot.base.BaseControllerTest;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.*;
import tech.yummy.chatbot.controller.manual.ManualAgentController;
import tech.yummy.chatbot.domain.manual.entity.Agent;
import tech.yummy.chatbot.domain.manual.entity.ManualSession;
import tech.yummy.chatbot.domain.manual.enums.AgentStatus;
import tech.yummy.chatbot.service.manual.ManualAgentService;
import tech.yummy.chatbot.service.manual.ManualMessageService;
import tech.yummy.chatbot.service.manual.ManualSessionService;
import tech.yummy.chatbot.service.manual.auth.ManualAuthService;
import tech.yummy.chatbot.service.manual.status.ManualStatusService;
import tech.yummy.chatbot.service.manual.transfer.ManualTransferService;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ManualAgentController 集成测试
 */
@WebMvcTest(ManualAgentController.class)
@DisplayName("坐席Controller集成测试")
public class ManualAgentControllerTest extends BaseControllerTest {

    @MockBean
    private ManualAgentService manualAgentService;

    @MockBean
    private ManualStatusService manualStatusService;

    @MockBean
    private ManualSessionService manualSessionService;

    @MockBean
    private ManualMessageService manualMessageService;

    @MockBean
    private ManualTransferService manualTransferService;

    @MockBean
    private ManualAuthService manualAuthService;

    private AgentDTO agentDTO;
    private Agent agent;
    private String testToken = "test-token-123";

    @BeforeEach
    public void setUp() {
        agentDTO = new AgentDTO();
        agentDTO.setAgentCode("AGENT_001");
        agentDTO.setAgentName("测试坐席");
        agentDTO.setUserId("agent_user_001");
        agentDTO.setMaxConcurrentSession(5);

        agent = new Agent();
        agent.setId(1L);
        agent.setAgentCode("AGENT_001");
        agent.setAgentName("测试坐席");
        agent.setUserId("agent_user_001");
        agent.setStatus(AgentStatus.ONLINE.getCode());
    }

    // ========== POST /api/agent/register ==========

    @Test
    @DisplayName("注册坐席 - 正常流程")
    public void testRegister_Success() throws Exception {
        // Given
        when(manualAgentService.registerAgent(any(AgentDTO.class))).thenReturn(1L);
        when(manualAgentService.getAgent(1L)).thenReturn(agent);

        // When & Then
        mockMvc.perform(post("/api/agent/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(agentDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.agentCode").value("AGENT_001"))
            .andExpect(jsonPath("$.agentName").value("测试坐席"));

        verify(manualAgentService, times(1)).registerAgent(any(AgentDTO.class));
        verify(manualAgentService, times(1)).getAgent(1L);
    }

    @Test
    @DisplayName("注册坐席 - 参数校验失败")
    public void testRegister_ValidationFailed() throws Exception {
        // Given: agentCode为空
        agentDTO.setAgentCode(null);

        // When & Then
        mockMvc.perform(post("/api/agent/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(agentDTO)))
            .andExpect(status().isBadRequest());

        verify(manualAgentService, never()).registerAgent(any());
    }

    // ========== POST /api/agent/unregister ==========

    @Test
    @DisplayName("注销坐席 - 正常流程")
    public void testUnregister_Success() throws Exception {
        // Given
        doNothing().when(manualAgentService).unregisterAgent(1L);

        // When & Then
        mockMvc.perform(post("/api/agent/unregister")
                .param("agentId", "1"))
            .andExpect(status().isOk());

        verify(manualAgentService, times(1)).unregisterAgent(1L);
    }

    // ========== POST /api/agent/login ==========

    @Test
    @DisplayName("坐席登录 - 正常流程")
    public void testLogin_Success() throws Exception {
        // Given
        AgentLoginRequestDTO loginRequest = new AgentLoginRequestDTO();
        loginRequest.setAgentId(1L);
        loginRequest.setOperator("admin");

        doNothing().when(manualAgentService).login(1L, "admin");
        when(manualAuthService.issueAgentToken(1L)).thenReturn(testToken);
        when(manualAgentService.getAgent(1L)).thenReturn(agent);

        // When & Then
        mockMvc.perform(post("/api/agent/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(loginRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").value(testToken))
            .andExpect(jsonPath("$.agent.id").value(1L))
            .andExpect(jsonPath("$.agent.agentCode").value("AGENT_001"));

        verify(manualAgentService, times(1)).login(1L, "admin");
        verify(manualAuthService, times(1)).issueAgentToken(1L);
    }

    @Test
    @DisplayName("坐席登录 - 参数校验失败")
    public void testLogin_ValidationFailed() throws Exception {
        // Given: agentId为空
        AgentLoginRequestDTO loginRequest = new AgentLoginRequestDTO();
        loginRequest.setOperator("admin");

        // When & Then
        mockMvc.perform(post("/api/agent/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(loginRequest)))
            .andExpect(status().isBadRequest());

        verify(manualAgentService, never()).login(anyLong(), anyString());
    }

    // ========== POST /api/agent/logout ==========

    @Test
    @DisplayName("坐席登出 - 正常流程")
    public void testLogout_Success() throws Exception {
        // Given
        when(manualAuthService.validateAgentToken(testToken)).thenReturn(1L);
        doNothing().when(manualAgentService).logout(1L, "admin");
        doNothing().when(manualAuthService).invalidateAgentToken(testToken);

        // When & Then
        mockMvc.perform(post("/api/agent/logout")
                .header("X-Agent-Token", testToken)
                .param("operator", "admin"))
            .andExpect(status().isOk());

        verify(manualAuthService, times(1)).validateAgentToken(testToken);
        verify(manualAgentService, times(1)).logout(1L, "admin");
        verify(manualAuthService, times(1)).invalidateAgentToken(testToken);
    }

    @Test
    @DisplayName("坐席登出 - token无效")
    public void testLogout_InvalidToken() throws Exception {
        // Given
        when(manualAuthService.validateAgentToken("invalid-token"))
            .thenThrow(new BizException("token无效"));

        // When & Then
        mockMvc.perform(post("/api/agent/logout")
                .header("X-Agent-Token", "invalid-token"))
            .andExpect(status().is5xxServerError());

        verify(manualAgentService, never()).logout(anyLong(), anyString());
    }

    // ========== POST /api/agent/status ==========

    @Test
    @DisplayName("更新坐席状态 - 正常流程")
    public void testUpdateStatus_Success() throws Exception {
        // Given
        AgentStatusUpdateDTO statusUpdate = new AgentStatusUpdateDTO();
        statusUpdate.setStatus(AgentStatus.BUSY.getCode());
        statusUpdate.setReason("处理客户问题");

        when(manualAuthService.validateAgentToken(testToken)).thenReturn(1L);
        doNothing().when(manualAgentService).updateStatus(eq(1L), any(), anyString(), any());
        doNothing().when(manualStatusService).updateAgentStatus(eq(1L), any(), anyString());

        // When & Then
        mockMvc.perform(post("/api/agent/status")
                .header("X-Agent-Token", testToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(statusUpdate)))
            .andExpect(status().isOk());

        verify(manualAgentService, times(1))
            .updateStatus(eq(1L), any(AgentStatus.class), eq("处理客户问题"), isNull());
    }

    @Test
    @DisplayName("更新坐席状态 - token与agentId不匹配")
    public void testUpdateStatus_TokenMismatch() throws Exception {
        // Given
        AgentStatusUpdateDTO statusUpdate = new AgentStatusUpdateDTO();
        statusUpdate.setAgentId(999L);
        statusUpdate.setStatus(AgentStatus.BUSY.getCode());

        when(manualAuthService.validateAgentToken(testToken)).thenReturn(1L);

        // When & Then
        mockMvc.perform(post("/api/agent/status")
                .header("X-Agent-Token", testToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(statusUpdate)))
            .andExpect(status().is5xxServerError());

        verify(manualAgentService, never()).updateStatus(anyLong(), any(), any(), any());
    }

    @Test
    @DisplayName("更新坐席状态 - status为空")
    public void testUpdateStatus_NullStatus() throws Exception {
        // Given
        AgentStatusUpdateDTO statusUpdate = new AgentStatusUpdateDTO();
        statusUpdate.setReason("测试");

        when(manualAuthService.validateAgentToken(testToken)).thenReturn(1L);

        // When & Then
        mockMvc.perform(post("/api/agent/status")
                .header("X-Agent-Token", testToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(statusUpdate)))
            .andExpect(status().is5xxServerError());
    }

    // ========== GET /api/agent/detail ==========

    @Test
    @DisplayName("获取坐席详情 - 正常流程")
    public void testGetDetail_Success() throws Exception {
        // Given
        when(manualAuthService.validateAgentToken(testToken)).thenReturn(1L);
        when(manualAgentService.getAgent(1L)).thenReturn(agent);

        // When & Then
        mockMvc.perform(get("/api/agent/detail")
                .header("X-Agent-Token", testToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.agentCode").value("AGENT_001"));

        verify(manualAgentService, times(1)).getAgent(1L);
    }

    // ========== POST /api/agent/skill-groups ==========

    @Test
    @DisplayName("更新技能组 - 正常流程")
    public void testUpdateSkillGroups_Success() throws Exception {
        // Given
        agentDTO.setSkillGroupIds(Arrays.asList(1L, 2L, 3L));
        when(manualAuthService.validateAgentToken(testToken)).thenReturn(1L);
        doNothing().when(manualAgentService).updateSkillGroups(eq(1L), any(AgentDTO.class));

        // When & Then
        mockMvc.perform(post("/api/agent/skill-groups")
                .header("X-Agent-Token", testToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(agentDTO)))
            .andExpect(status().isOk());

        verify(manualAgentService, times(1)).updateSkillGroups(eq(1L), any(AgentDTO.class));
    }

    // ========== GET /api/agent/queues ==========

    @Test
    @DisplayName("获取待处理队列 - 正常流程")
    public void testGetQueues_Success() throws Exception {
        // Given
        QueueStatusDTO queueStatus = new QueueStatusDTO();
        queueStatus.setSkillGroupId(1L);
        queueStatus.setWaitingCount(5);

        when(manualAuthService.validateAgentToken(testToken)).thenReturn(1L);
        when(manualAgentService.getPendingQueues(1L))
            .thenReturn(Arrays.asList(queueStatus));

        // When & Then
        mockMvc.perform(get("/api/agent/queues")
                .header("X-Agent-Token", testToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].skillGroupId").value(1L));

        verify(manualAgentService, times(1)).getPendingQueues(1L);
    }

    // ========== GET /api/agent/sessions ==========

    @Test
    @DisplayName("获取坐席会话列表 - 正常流程")
    public void testGetSessions_Success() throws Exception {
        // Given
        ManualSession session = new ManualSession();
        session.setSessionId("SESSION_001");
        session.setAgentId(1L);

        when(manualAuthService.validateAgentToken(testToken)).thenReturn(1L);
        when(manualSessionService.listAgentSessions(1L))
            .thenReturn(Arrays.asList(session));

        // When & Then
        mockMvc.perform(get("/api/agent/sessions")
                .header("X-Agent-Token", testToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].sessionId").value("SESSION_001"));

        verify(manualSessionService, times(1)).listAgentSessions(1L);
    }

    // ========== POST /api/agent/session/accept ==========

    @Test
    @DisplayName("接受会话 - 正常流程")
    public void testAcceptSession_Success() throws Exception {
        // Given
        when(manualAuthService.validateAgentToken(testToken)).thenReturn(1L);
        doNothing().when(manualSessionService).acceptSession("SESSION_001", 1L);

        // When & Then
        mockMvc.perform(post("/api/agent/session/accept")
                .header("X-Agent-Token", testToken)
                .param("sessionId", "SESSION_001"))
            .andExpect(status().isOk());

        verify(manualSessionService, times(1)).acceptSession("SESSION_001", 1L);
    }

    // ========== POST /api/agent/session/close ==========

    @Test
    @DisplayName("关闭会话 - 正常流程")
    public void testCloseSession_Success() throws Exception {
        // Given
        when(manualAuthService.validateAgentToken(testToken)).thenReturn(1L);
        doNothing().when(manualSessionService).endSession(anyString(), any());

        // When & Then
        mockMvc.perform(post("/api/agent/session/close")
                .header("X-Agent-Token", testToken)
                .param("sessionId", "SESSION_001")
                .param("status", "3"))
            .andExpect(status().isOk());

        verify(manualSessionService, times(1)).endSession(anyString(), any());
    }

    @Test
    @DisplayName("关闭会话 - 使用默认状态")
    public void testCloseSession_DefaultStatus() throws Exception {
        // Given
        when(manualAuthService.validateAgentToken(testToken)).thenReturn(1L);
        doNothing().when(manualSessionService).endSession(anyString(), any());

        // When & Then
        mockMvc.perform(post("/api/agent/session/close")
                .header("X-Agent-Token", testToken)
                .param("sessionId", "SESSION_001"))
            .andExpect(status().isOk());

        verify(manualSessionService, times(1)).endSession(anyString(), any());
    }

    // ========== POST /api/agent/message/send ==========

    @Test
    @DisplayName("发送消息 - 正常流程")
    public void testSendMessage_Success() throws Exception {
        // Given
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setSessionId("SESSION_001");
        messageDTO.setContent("坐席回复消息");

        when(manualAuthService.validateAgentToken(testToken)).thenReturn(1L);
        doNothing().when(manualMessageService).sendMessage(any(MessageDTO.class));

        // When & Then
        mockMvc.perform(post("/api/agent/message/send")
                .header("X-Agent-Token", testToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(messageDTO)))
            .andExpect(status().isOk());

        verify(manualMessageService, times(1)).sendMessage(argThat(msg ->
            msg.getSenderType() == 1 && msg.getSenderId().equals("1")
        ));
    }

    // ========== POST /api/agent/session/transfer ==========

    @Test
    @DisplayName("转接会话 - 正常流程")
    public void testTransferSession_Success() throws Exception {
        // Given
        TransferRequestDTO transferRequest = new TransferRequestDTO();
        transferRequest.setSessionId("SESSION_001");
        transferRequest.setToAgentId(2L);
        transferRequest.setTransferDesc("专业技能需求");

        when(manualAuthService.validateAgentToken(testToken)).thenReturn(1L);
        doNothing().when(manualTransferService).requestTransfer(any(TransferRequestDTO.class));

        // When & Then
        mockMvc.perform(post("/api/agent/session/transfer")
                .header("X-Agent-Token", testToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(transferRequest)))
            .andExpect(status().isOk());

        verify(manualTransferService, times(1)).requestTransfer(argThat(req ->
            req.getFromAgentId().equals(1L)
        ));
    }
}
