package tech.yummy.chatbot.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import tech.yummy.chatbot.base.BaseControllerTest;
import tech.yummy.chatbot.controller.dto.manual.AssignmentDirectRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.AssignmentNextRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.AssignmentResultDTO;
import tech.yummy.chatbot.controller.manual.ManualAssignmentController;
import tech.yummy.chatbot.service.manual.queue.AssignmentService;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ManualAssignmentController 集成测试
 */
@WebMvcTest(ManualAssignmentController.class)
@DisplayName("分配Controller集成测试")
public class ManualAssignmentControllerTest extends BaseControllerTest {

    @MockBean
    private AssignmentService assignmentService;

    private AssignmentNextRequestDTO nextRequest;
    private AssignmentDirectRequestDTO directRequest;
    private AssignmentResultDTO assignmentResult;

    @BeforeEach
    public void setUp() {
        nextRequest = new AssignmentNextRequestDTO();
        nextRequest.setSkillGroupId(1L);

        directRequest = new AssignmentDirectRequestDTO();
        directRequest.setSessionId("SESSION_001");
        directRequest.setAgentId(100L);

        assignmentResult = new AssignmentResultDTO();
        assignmentResult.setSessionId("SESSION_001");
        assignmentResult.setAgentId(100L);
        assignmentResult.setAssigned(true);
    }

    // ========== POST /api/manual/assignment/next ==========

    @Test
    @DisplayName("分配下一个会话 - 正常流程")
    public void testAssignNext_Success() throws Exception {
        // Given
        when(assignmentService.assignNext(1L)).thenReturn(assignmentResult);

        // When & Then
        mockMvc.perform(post("/api/manual/assignment/next")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(nextRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sessionId").value("SESSION_001"))
            .andExpect(jsonPath("$.agentId").value(100L))
            .andExpect(jsonPath("$.assigned").value(true));

        verify(assignmentService, times(1)).assignNext(1L);
    }

    @Test
    @DisplayName("分配下一个会话 - skillGroupId为空")
    public void testAssignNext_NullSkillGroupId() throws Exception {
        // Given: skillGroupId为空
        nextRequest.setSkillGroupId(null);

        // When & Then
        mockMvc.perform(post("/api/manual/assignment/next")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(nextRequest)))
            .andExpect(status().is5xxServerError());

        verify(assignmentService, never()).assignNext(any());
    }

    // ========== POST /api/manual/assignment/direct ==========

    @Test
    @DisplayName("直接分配坐席 - 正常流程")
    public void testAssignToAgent_Success() throws Exception {
        // Given
        when(assignmentService.assignToAgent("SESSION_001", 100L))
            .thenReturn(assignmentResult);

        // When & Then
        mockMvc.perform(post("/api/manual/assignment/direct")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(directRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sessionId").value("SESSION_001"))
            .andExpect(jsonPath("$.agentId").value(100L));

        verify(assignmentService, times(1)).assignToAgent("SESSION_001", 100L);
    }

    @Test
    @DisplayName("直接分配坐席 - sessionId为空")
    public void testAssignToAgent_NullSessionId() throws Exception {
        // Given: sessionId为空
        directRequest.setSessionId(null);

        // When & Then
        mockMvc.perform(post("/api/manual/assignment/direct")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(directRequest)))
            .andExpect(status().is5xxServerError());

        verify(assignmentService, never()).assignToAgent(anyString(), anyLong());
    }

    @Test
    @DisplayName("直接分配坐席 - agentId为空")
    public void testAssignToAgent_NullAgentId() throws Exception {
        // Given: agentId为空
        directRequest.setAgentId(null);

        // When & Then
        mockMvc.perform(post("/api/manual/assignment/direct")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(directRequest)))
            .andExpect(status().is5xxServerError());

        verify(assignmentService, never()).assignToAgent(anyString(), anyLong());
    }

    // ========== POST /api/manual/assignment/rebalance ==========

    @Test
    @DisplayName("重新平衡 - 正常流程")
    public void testRebalance_Success() throws Exception {
        // Given
        doNothing().when(assignmentService).rebalance(1L);

        // When & Then
        mockMvc.perform(post("/api/manual/assignment/rebalance")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(nextRequest)))
            .andExpect(status().isOk());

        verify(assignmentService, times(1)).rebalance(1L);
    }

    @Test
    @DisplayName("重新平衡 - skillGroupId为空")
    public void testRebalance_NullSkillGroupId() throws Exception {
        // Given: skillGroupId为空
        nextRequest.setSkillGroupId(null);

        // When & Then
        mockMvc.perform(post("/api/manual/assignment/rebalance")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(nextRequest)))
            .andExpect(status().is5xxServerError());

        verify(assignmentService, never()).rebalance(any());
    }
}
