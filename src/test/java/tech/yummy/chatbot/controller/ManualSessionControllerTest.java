package tech.yummy.chatbot.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import tech.yummy.chatbot.base.BaseControllerTest;
import tech.yummy.chatbot.controller.dto.manual.MessageDTO;
import tech.yummy.chatbot.controller.dto.manual.SessionDTO;
import tech.yummy.chatbot.controller.dto.manual.TransferRequestDTO;
import tech.yummy.chatbot.controller.manual.ManualSessionController;
import tech.yummy.chatbot.domain.manual.entity.ManualMessage;
import tech.yummy.chatbot.domain.manual.entity.ManualSession;
import tech.yummy.chatbot.domain.manual.enums.SessionStatus;
import tech.yummy.chatbot.service.manual.ManualMessageService;
import tech.yummy.chatbot.service.manual.ManualSessionService;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ManualSessionController 集成测试
 */
@WebMvcTest(ManualSessionController.class)
@DisplayName("会话Controller集成测试")
public class ManualSessionControllerTest extends BaseControllerTest {

    @MockBean
    private ManualSessionService manualSessionService;

    @MockBean
    private ManualMessageService manualMessageService;

    private SessionDTO sessionDTO;
    private ManualSession manualSession;
    private MessageDTO messageDTO;
    private ManualMessage manualMessage;

    @BeforeEach
    public void setUp() {
        sessionDTO = new SessionDTO();
        sessionDTO.setSessionId("SESSION_001");
        sessionDTO.setUserId("user_123");
        sessionDTO.setSkillGroupId(1L);
        sessionDTO.setPriority(5);

        manualSession = new ManualSession();
        manualSession.setId(1L);
        manualSession.setSessionId("SESSION_001");
        manualSession.setUserId("user_123");
        manualSession.setStatus(SessionStatus.QUEUING.getCode());
        manualSession.setStartedAt(new Date());

        messageDTO = new MessageDTO();
        messageDTO.setSessionId("SESSION_001");
        messageDTO.setMessageId("MSG_001");
        messageDTO.setSenderId("user_123");
        messageDTO.setContent("测试消息");

        manualMessage = new ManualMessage();
        manualMessage.setId(1L);
        manualMessage.setMessageId("MSG_001");
        manualMessage.setSessionId("SESSION_001");
        manualMessage.setContent("测试消息");
    }

    // ========== POST /api/manual/session/start ==========

    @Test
    @DisplayName("开始会话 - 正常流程")
    public void testStartSession_Success() throws Exception {
        // Given
        when(manualSessionService.createSession(any(SessionDTO.class)))
            .thenReturn(manualSession);

        // When & Then
        mockMvc.perform(post("/api/manual/session/start")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(sessionDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.sessionId").value("SESSION_001"))
            .andExpect(jsonPath("$.data.userId").value("user_123"));

        verify(manualSessionService, times(1)).createSession(any(SessionDTO.class));
    }

    @Test
    @DisplayName("开始会话 - 参数校验失败")
    public void testStartSession_ValidationFailed() throws Exception {
        // Given: sessionId为空
        sessionDTO.setSessionId(null);

        // When & Then
        mockMvc.perform(post("/api/manual/session/start")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(sessionDTO)))
            .andExpect(status().isBadRequest());

        verify(manualSessionService, never()).createSession(any());
    }

    // ========== GET /api/manual/session/status ==========

    @Test
    @DisplayName("查询会话状态 - 成功")
    public void testGetSessionStatus_Success() throws Exception {
        // Given
        when(manualSessionService.getSessionDetail("SESSION_001"))
            .thenReturn(manualSession);

        // When & Then
        mockMvc.perform(get("/api/manual/session/status")
                .param("sessionId", "SESSION_001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.sessionId").value("SESSION_001"))
            .andExpect(jsonPath("$.data.status").value(SessionStatus.QUEUING.getCode()));

        verify(manualSessionService, times(1)).getSessionDetail("SESSION_001");
    }

    @Test
    @DisplayName("查询会话状态 - 会话不存在")
    public void testGetSessionStatus_NotFound() throws Exception {
        // Given
        when(manualSessionService.getSessionDetail("NOT_EXIST"))
            .thenReturn(null);

        // When & Then
        mockMvc.perform(get("/api/manual/session/status")
                .param("sessionId", "NOT_EXIST"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data").isEmpty());
    }

    // ========== POST /api/manual/session/end ==========

    @Test
    @DisplayName("结束会话 - 正常流程")
    public void testEndSession_Success() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("sessionId", "SESSION_001");
        request.put("reason", "用户主动结束");

        doNothing().when(manualSessionService)
            .endSession(eq("SESSION_001"), any(SessionStatus.class));

        // When & Then
        mockMvc.perform(post("/api/manual/session/end")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0));

        verify(manualSessionService, times(1))
            .endSession(eq("SESSION_001"), any(SessionStatus.class));
    }

    // ========== POST /api/manual/session/accept ==========

    @Test
    @DisplayName("接受会话 - 正常流程")
    public void testAcceptSession_Success() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("sessionId", "SESSION_001");
        request.put("agentId", 100L);

        doNothing().when(manualSessionService)
            .acceptSession("SESSION_001", 100L);

        // When & Then
        mockMvc.perform(post("/api/manual/session/accept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0));

        verify(manualSessionService, times(1)).acceptSession("SESSION_001", 100L);
    }

    // ========== POST /api/manual/session/status/update ==========

    @Test
    @DisplayName("更新会话状态 - 正常流程")
    public void testUpdateSessionStatus_Success() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("sessionId", "SESSION_001");
        request.put("status", SessionStatus.IN_PROGRESS.getCode());

        doNothing().when(manualSessionService)
            .updateSessionStatus(eq("SESSION_001"), any(SessionStatus.class));

        // When & Then
        mockMvc.perform(post("/api/manual/session/status/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0));

        verify(manualSessionService, times(1))
            .updateSessionStatus(eq("SESSION_001"), any(SessionStatus.class));
    }

    // ========== POST /api/manual/session/transfer ==========

    @Test
    @DisplayName("转接会话 - 正常流程")
    public void testTransferSession_Success() throws Exception {
        // Given
        TransferRequestDTO transferRequest = new TransferRequestDTO();
        transferRequest.setSessionId("SESSION_001");
        transferRequest.setFromAgentId(100L);
        transferRequest.setToAgentId(200L);
        transferRequest.setTransferDesc("专业技能需求");

        doNothing().when(manualSessionService)
            .transferSession(any(TransferRequestDTO.class));

        // When & Then
        mockMvc.perform(post("/api/manual/session/transfer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(transferRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0));

        verify(manualSessionService, times(1))
            .transferSession(any(TransferRequestDTO.class));
    }

    // ========== POST /api/manual/session/message/send ==========

    @Test
    @DisplayName("发送消息 - 正常流程")
    public void testSendMessage_Success() throws Exception {
        // Given
        when(manualMessageService.sendMessage(any(MessageDTO.class)))
            .thenReturn(manualMessage);

        // When & Then
        mockMvc.perform(post("/api/manual/session/message/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(messageDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.messageId").value("MSG_001"))
            .andExpect(jsonPath("$.data.sessionId").value("SESSION_001"));

        verify(manualMessageService, times(1)).sendMessage(any(MessageDTO.class));
    }

    @Test
    @DisplayName("发送消息 - 参数校验失败")
    public void testSendMessage_ValidationFailed() throws Exception {
        // Given: sessionId为空
        messageDTO.setSessionId(null);

        // When & Then
        mockMvc.perform(post("/api/manual/session/message/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(messageDTO)))
            .andExpect(status().isBadRequest());

        verify(manualMessageService, never()).sendMessage(any());
    }

    // ========== GET /api/manual/session/message/history ==========

    @Test
    @DisplayName("查询消息历史 - 成功")
    public void testGetMessageHistory_Success() throws Exception {
        // Given
        when(manualSessionService.listSessionMessages(eq("SESSION_001"), anyInt()))
            .thenReturn(Arrays.asList(manualMessage));

        // When & Then
        mockMvc.perform(get("/api/manual/session/message/history")
                .param("sessionId", "SESSION_001")
                .param("limit", "50"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data").isArray())
            .andExpect(jsonPath("$.data[0].messageId").value("MSG_001"));

        verify(manualSessionService, times(1)).listSessionMessages("SESSION_001", 50);
    }

    @Test
    @DisplayName("查询消息历史 - 使用默认limit")
    public void testGetMessageHistory_DefaultLimit() throws Exception {
        // Given
        when(manualSessionService.listSessionMessages(eq("SESSION_001"), isNull()))
            .thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/api/manual/session/message/history")
                .param("sessionId", "SESSION_001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0));

        verify(manualSessionService, times(1)).listSessionMessages("SESSION_001", null);
    }

    // ========== GET /api/manual/session/list ==========

    @Test
    @DisplayName("查询会话列表 - 成功")
    public void testListSessions_Success() throws Exception {
        // Given
        when(manualSessionService.listUserSessions(eq("user_123"), any(), any()))
            .thenReturn(Arrays.asList(manualSession));

        // When & Then
        mockMvc.perform(get("/api/manual/session/list")
                .param("userId", "user_123"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data").isArray())
            .andExpect(jsonPath("$.data[0].sessionId").value("SESSION_001"));

        verify(manualSessionService, times(1))
            .listUserSessions(eq("user_123"), any(), any());
    }
}
