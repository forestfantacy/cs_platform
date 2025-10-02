package tech.yummy.chatbot.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import tech.yummy.chatbot.base.BaseControllerTest;
import tech.yummy.chatbot.controller.dto.manual.AgentStatusUpdateDTO;
import tech.yummy.chatbot.controller.dto.manual.SessionStatusUpdateDTO;
import tech.yummy.chatbot.controller.dto.manual.StatusOverviewDTO;
import tech.yummy.chatbot.controller.manual.ManualStatusController;
import tech.yummy.chatbot.domain.manual.enums.AgentStatus;
import tech.yummy.chatbot.domain.manual.enums.SessionStatus;
import tech.yummy.chatbot.service.manual.status.ManualStatusService;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ManualStatusController 集成测试
 */
@WebMvcTest(ManualStatusController.class)
@DisplayName("状态Controller集成测试")
public class ManualStatusControllerTest extends BaseControllerTest {

    @MockBean
    private ManualStatusService manualStatusService;

    private AgentStatusUpdateDTO agentStatusUpdate;
    private SessionStatusUpdateDTO sessionStatusUpdate;
    private StatusOverviewDTO statusOverview;

    @BeforeEach
    public void setUp() {
        agentStatusUpdate = new AgentStatusUpdateDTO();
        agentStatusUpdate.setAgentId(1L);
        agentStatusUpdate.setStatus(AgentStatus.BUSY.getCode());
        agentStatusUpdate.setReason("处理客户问题");

        sessionStatusUpdate = new SessionStatusUpdateDTO();
        sessionStatusUpdate.setSessionId("SESSION_001");
        sessionStatusUpdate.setStatus(SessionStatus.IN_PROGRESS.getCode());

        statusOverview = new StatusOverviewDTO();
        statusOverview.setSkillGroupId(1L);
        statusOverview.setOnlineAgents(10);
        statusOverview.setAvailableAgents(5);
        statusOverview.setWaitingSessions(3);
    }

    // ========== POST /api/manual/status/agent ==========

    @Test
    @DisplayName("更新坐席状态 - 正常流程")
    public void testUpdateAgentStatus_Success() throws Exception {
        // Given
        doNothing().when(manualStatusService)
            .updateAgentStatus(eq(1L), any(AgentStatus.class), eq("处理客户问题"));

        // When & Then
        mockMvc.perform(post("/api/manual/status/agent")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(agentStatusUpdate)))
            .andExpect(status().isOk());

        verify(manualStatusService, times(1))
            .updateAgentStatus(eq(1L), eq(AgentStatus.BUSY), eq("处理客户问题"));
    }

    @Test
    @DisplayName("更新坐席状态 - agentId为空")
    public void testUpdateAgentStatus_NullAgentId() throws Exception {
        // Given: agentId为空
        agentStatusUpdate.setAgentId(null);

        // When & Then
        mockMvc.perform(post("/api/manual/status/agent")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(agentStatusUpdate)))
            .andExpect(status().is5xxServerError());

        verify(manualStatusService, never()).updateAgentStatus(anyLong(), any(), any());
    }

    @Test
    @DisplayName("更新坐席状态 - status为空")
    public void testUpdateAgentStatus_NullStatus() throws Exception {
        // Given: status为空
        agentStatusUpdate.setStatus(null);

        // When & Then
        mockMvc.perform(post("/api/manual/status/agent")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(agentStatusUpdate)))
            .andExpect(status().is5xxServerError());

        verify(manualStatusService, never()).updateAgentStatus(anyLong(), any(), any());
    }

    @Test
    @DisplayName("更新坐席状态 - 非法状态编码")
    public void testUpdateAgentStatus_InvalidStatusCode() throws Exception {
        // Given: 非法状态编码
        agentStatusUpdate.setStatus(999);

        // When & Then
        mockMvc.perform(post("/api/manual/status/agent")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(agentStatusUpdate)))
            .andExpect(status().is5xxServerError());

        verify(manualStatusService, never()).updateAgentStatus(anyLong(), any(), any());
    }

    // ========== POST /api/manual/status/session ==========

    @Test
    @DisplayName("更新会话状态 - 正常流程")
    public void testUpdateSessionStatus_Success() throws Exception {
        // Given
        doNothing().when(manualStatusService)
            .updateSessionStatus(eq("SESSION_001"), any(SessionStatus.class));

        // When & Then
        mockMvc.perform(post("/api/manual/status/session")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(sessionStatusUpdate)))
            .andExpect(status().isOk());

        verify(manualStatusService, times(1))
            .updateSessionStatus("SESSION_001", SessionStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("更新会话状态 - sessionId为空")
    public void testUpdateSessionStatus_NullSessionId() throws Exception {
        // Given: sessionId为空
        sessionStatusUpdate.setSessionId(null);

        // When & Then
        mockMvc.perform(post("/api/manual/status/session")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(sessionStatusUpdate)))
            .andExpect(status().is5xxServerError());

        verify(manualStatusService, never()).updateSessionStatus(anyString(), any());
    }

    @Test
    @DisplayName("更新会话状态 - status为空")
    public void testUpdateSessionStatus_NullStatus() throws Exception {
        // Given: status为空
        sessionStatusUpdate.setStatus(null);

        // When & Then
        mockMvc.perform(post("/api/manual/status/session")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(sessionStatusUpdate)))
            .andExpect(status().is5xxServerError());

        verify(manualStatusService, never()).updateSessionStatus(anyString(), any());
    }

    @Test
    @DisplayName("更新会话状态 - 非法状态编码")
    public void testUpdateSessionStatus_InvalidStatusCode() throws Exception {
        // Given: 非法状态编码
        sessionStatusUpdate.setStatus(999);

        // When & Then
        mockMvc.perform(post("/api/manual/status/session")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(sessionStatusUpdate)))
            .andExpect(status().is5xxServerError());

        verify(manualStatusService, never()).updateSessionStatus(anyString(), any());
    }

    // ========== GET /api/manual/status/overview ==========

    @Test
    @DisplayName("查询状态概览 - 正常流程")
    public void testGetOverview_Success() throws Exception {
        // Given
        when(manualStatusService.statusOverview(1L)).thenReturn(statusOverview);

        // When & Then
        mockMvc.perform(get("/api/manual/status/overview")
                .param("skillGroupId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.skillGroupId").value(1L))
            .andExpect(jsonPath("$.onlineAgents").value(10))
            .andExpect(jsonPath("$.availableAgents").value(5))
            .andExpect(jsonPath("$.waitingSessions").value(3));

        verify(manualStatusService, times(1)).statusOverview(1L);
    }

    @Test
    @DisplayName("查询状态概览 - skillGroupId为空")
    public void testGetOverview_NullSkillGroupId() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/manual/status/overview"))
            .andExpect(status().isBadRequest());

        verify(manualStatusService, never()).statusOverview(any());
    }

    @Test
    @DisplayName("查询状态概览 - skillGroupId为空字符串")
    public void testGetOverview_EmptySkillGroupId() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/manual/status/overview")
                .param("skillGroupId", ""))
            .andExpect(status().isBadRequest());

        verify(manualStatusService, never()).statusOverview(any());
    }
}
