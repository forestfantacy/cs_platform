package tech.yummy.chatbot.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import tech.yummy.chatbot.base.BaseControllerTest;
import tech.yummy.chatbot.controller.dto.manual.*;
import tech.yummy.chatbot.controller.manual.ManualQueueController;
import tech.yummy.chatbot.service.manual.queue.QueueService;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ManualQueueController 集成测试
 */
@WebMvcTest(ManualQueueController.class)
@DisplayName("队列Controller集成测试")
public class ManualQueueControllerTest extends BaseControllerTest {

    @MockBean
    private QueueService queueService;

    private QueueEnqueueRequestDTO enqueueRequest;
    private QueueStatusDTO queueStatus;
    private QueueCancelRequestDTO cancelRequest;

    @BeforeEach
    public void setUp() {
        enqueueRequest = new QueueEnqueueRequestDTO();
        enqueueRequest.setSessionId("SESSION_001");
        enqueueRequest.setSkillGroupId(1L);
        enqueueRequest.setPriority(5);

        queueStatus = new QueueStatusDTO();
        queueStatus.setSkillGroupId(1L);
        queueStatus.setWaitingCount(10);
        queueStatus.setOnlineAgentCount(5);
        queueStatus.setAvailableAgentCount(3);

        cancelRequest = new QueueCancelRequestDTO();
        cancelRequest.setSessionId("SESSION_001");
    }

    // ========== POST /api/manual/queue/enqueue ==========

    @Test
    @DisplayName("入队 - 正常流程")
    public void testEnqueue_Success() throws Exception {
        // Given
        when(queueService.enqueue(any(QueueEnqueueRequestDTO.class)))
            .thenReturn(queueStatus);

        // When & Then
        mockMvc.perform(post("/api/manual/queue/enqueue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(enqueueRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.skillGroupId").value(1L))
            .andExpect(jsonPath("$.waitingCount").value(10));

        verify(queueService, times(1)).enqueue(any(QueueEnqueueRequestDTO.class));
    }

    @Test
    @DisplayName("入队 - 参数校验失败")
    public void testEnqueue_ValidationFailed() throws Exception {
        // Given: sessionId为空
        enqueueRequest.setSessionId(null);

        // When & Then
        mockMvc.perform(post("/api/manual/queue/enqueue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(enqueueRequest)))
            .andExpect(status().isBadRequest());

        verify(queueService, never()).enqueue(any());
    }

    @Test
    @DisplayName("入队 - skillGroupId为空")
    public void testEnqueue_NullSkillGroupId() throws Exception {
        // Given: skillGroupId为空
        enqueueRequest.setSkillGroupId(null);

        // When & Then
        mockMvc.perform(post("/api/manual/queue/enqueue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(enqueueRequest)))
            .andExpect(status().isBadRequest());

        verify(queueService, never()).enqueue(any());
    }

    // ========== DELETE /api/manual/queue/cancel ==========

    @Test
    @DisplayName("取消排队 - 正常流程")
    public void testCancel_Success() throws Exception {
        // Given
        doNothing().when(queueService).cancel("SESSION_001");

        // When & Then
        mockMvc.perform(delete("/api/manual/queue/cancel")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(cancelRequest)))
            .andExpect(status().isOk());

        verify(queueService, times(1)).cancel("SESSION_001");
    }

    @Test
    @DisplayName("取消排队 - sessionId为空")
    public void testCancel_NullSessionId() throws Exception {
        // Given: sessionId为空
        cancelRequest.setSessionId(null);

        // When & Then
        mockMvc.perform(delete("/api/manual/queue/cancel")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(cancelRequest)))
            .andExpect(status().is5xxServerError());

        verify(queueService, never()).cancel(anyString());
    }

    // ========== GET /api/manual/queue/position ==========

    @Test
    @DisplayName("查询排队位置 - 正常流程")
    public void testGetPosition_Success() throws Exception {
        // Given
        when(queueService.getPosition("SESSION_001")).thenReturn(5);

        // When & Then
        mockMvc.perform(get("/api/manual/queue/position")
                .param("sessionId", "SESSION_001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sessionId").value("SESSION_001"))
            .andExpect(jsonPath("$.position").value(5));

        verify(queueService, times(1)).getPosition("SESSION_001");
    }

    @Test
    @DisplayName("查询排队位置 - sessionId为空")
    public void testGetPosition_MissingSessionId() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/manual/queue/position"))
            .andExpect(status().isBadRequest());

        verify(queueService, never()).getPosition(anyString());
    }

    @Test
    @DisplayName("查询排队位置 - 不在队列中返回null")
    public void testGetPosition_NotInQueue() throws Exception {
        // Given
        when(queueService.getPosition("SESSION_999")).thenReturn(null);

        // When & Then
        mockMvc.perform(get("/api/manual/queue/position")
                .param("sessionId", "SESSION_999"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sessionId").value("SESSION_999"))
            .andExpect(jsonPath("$.position").isEmpty());

        verify(queueService, times(1)).getPosition("SESSION_999");
    }

    // ========== POST /api/manual/queue/timeout/mark ==========

    @Test
    @DisplayName("标记超时 - 指定技能组")
    public void testMarkTimeout_WithSkillGroup() throws Exception {
        // Given
        QueueTimeoutRequestDTO timeoutRequest = new QueueTimeoutRequestDTO();
        timeoutRequest.setSkillGroupId(1L);

        doNothing().when(queueService).markTimeouts(1L);

        // When & Then
        mockMvc.perform(post("/api/manual/queue/timeout/mark")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(timeoutRequest)))
            .andExpect(status().isOk());

        verify(queueService, times(1)).markTimeouts(1L);
    }

    @Test
    @DisplayName("标记超时 - 全局标记")
    public void testMarkTimeout_Global() throws Exception {
        // Given
        doNothing().when(queueService).markTimeouts(null);

        // When & Then: request为空
        mockMvc.perform(post("/api/manual/queue/timeout/mark")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());

        verify(queueService, times(1)).markTimeouts(null);
    }

    @Test
    @DisplayName("标记超时 - request对象为空但skillGroupId为null")
    public void testMarkTimeout_RequestWithNullSkillGroupId() throws Exception {
        // Given
        QueueTimeoutRequestDTO timeoutRequest = new QueueTimeoutRequestDTO();
        // skillGroupId默认为null

        doNothing().when(queueService).markTimeouts(null);

        // When & Then
        mockMvc.perform(post("/api/manual/queue/timeout/mark")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(timeoutRequest)))
            .andExpect(status().isOk());

        verify(queueService, times(1)).markTimeouts(null);
    }

    // ========== GET /api/manual/queue/status ==========

    @Test
    @DisplayName("查询队列状态 - 正常流程")
    public void testGetStatus_Success() throws Exception {
        // Given
        when(queueService.getQueueStatus(1L)).thenReturn(queueStatus);

        // When & Then
        mockMvc.perform(get("/api/manual/queue/status")
                .param("skillGroupId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.skillGroupId").value(1L))
            .andExpect(jsonPath("$.waitingCount").value(10));

        verify(queueService, times(1)).getQueueStatus(1L);
    }

    @Test
    @DisplayName("查询队列状态 - skillGroupId为空")
    public void testGetStatus_NullSkillGroupId() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/manual/queue/status"))
            .andExpect(status().isBadRequest());

        verify(queueService, never()).getQueueStatus(any());
    }

    @Test
    @DisplayName("查询队列状态 - skillGroupId为空字符串")
    public void testGetStatus_EmptySkillGroupId() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/manual/queue/status")
                .param("skillGroupId", ""))
            .andExpect(status().isBadRequest());

        verify(queueService, never()).getQueueStatus(any());
    }
}
