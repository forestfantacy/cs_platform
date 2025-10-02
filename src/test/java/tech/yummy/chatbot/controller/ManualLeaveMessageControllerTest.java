package tech.yummy.chatbot.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import tech.yummy.chatbot.base.BaseControllerTest;
import tech.yummy.chatbot.controller.dto.manual.LeaveMessageAssignRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.LeaveMessageCreateRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.LeaveMessageReplyRequestDTO;
import tech.yummy.chatbot.controller.manual.ManualLeaveMessageController;
import tech.yummy.chatbot.domain.manual.entity.LeaveMessage;
import tech.yummy.chatbot.service.manual.ManualLeaveMessageService;

import java.util.Arrays;
import java.util.Date;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ManualLeaveMessageController 集成测试
 */
@WebMvcTest(ManualLeaveMessageController.class)
@DisplayName("留言Controller集成测试")
public class ManualLeaveMessageControllerTest extends BaseControllerTest {

    @MockBean
    private ManualLeaveMessageService manualLeaveMessageService;

    private LeaveMessageCreateRequestDTO createRequest;
    private LeaveMessageAssignRequestDTO assignRequest;
    private LeaveMessageReplyRequestDTO replyRequest;
    private LeaveMessage leaveMessage;

    @BeforeEach
    public void setUp() {
        createRequest = new LeaveMessageCreateRequestDTO();
        createRequest.setUserId("user_123");
        createRequest.setSkillGroupId(1L);
        createRequest.setContent("用户留言内容");
        createRequest.setContact("user@example.com");
        createRequest.setSource(1);

        assignRequest = new LeaveMessageAssignRequestDTO();
        assignRequest.setMessageId(1L);
        assignRequest.setAgentId(100L);

        replyRequest = new LeaveMessageReplyRequestDTO();
        replyRequest.setMessageId(1L);
        replyRequest.setReplyContent("坐席回复内容");
        replyRequest.setAgentId(100L);

        leaveMessage = new LeaveMessage();
        leaveMessage.setId(1L);
        leaveMessage.setUserId("user_123");
        leaveMessage.setContent("用户留言内容");
        leaveMessage.setStatus(0);
        leaveMessage.setCreateTime(new Date());
    }

    // ========== POST /api/manual/leave/create ==========

    @Test
    @DisplayName("创建留言 - 正常流程")
    public void testCreate_Success() throws Exception {
        // Given
        when(manualLeaveMessageService.createLeaveMessage(any(LeaveMessageCreateRequestDTO.class)))
            .thenReturn(leaveMessage);

        // When & Then
        mockMvc.perform(post("/api/manual/leave/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(createRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.userId").value("user_123"))
            .andExpect(jsonPath("$.content").value("用户留言内容"));

        verify(manualLeaveMessageService, times(1))
            .createLeaveMessage(any(LeaveMessageCreateRequestDTO.class));
    }

    @Test
    @DisplayName("创建留言 - 参数校验失败")
    public void testCreate_ValidationFailed() throws Exception {
        // Given: userId为空
        createRequest.setUserId(null);

        // When & Then
        mockMvc.perform(post("/api/manual/leave/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(createRequest)))
            .andExpect(status().isBadRequest());

        verify(manualLeaveMessageService, never()).createLeaveMessage(any());
    }

    // ========== POST /api/manual/leave/assign ==========

    @Test
    @DisplayName("分配留言 - 正常流程")
    public void testAssign_Success() throws Exception {
        // Given
        leaveMessage.setAssignAgentId(100L);
        when(manualLeaveMessageService.assignLeaveMessage(any(LeaveMessageAssignRequestDTO.class)))
            .thenReturn(leaveMessage);

        // When & Then
        mockMvc.perform(post("/api/manual/leave/assign")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(assignRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.assignAgentId").value(100L));

        verify(manualLeaveMessageService, times(1))
            .assignLeaveMessage(any(LeaveMessageAssignRequestDTO.class));
    }

    @Test
    @DisplayName("分配留言 - 参数校验失败")
    public void testAssign_ValidationFailed() throws Exception {
        // Given: messageId为空
        assignRequest.setMessageId(null);

        // When & Then
        mockMvc.perform(post("/api/manual/leave/assign")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(assignRequest)))
            .andExpect(status().isBadRequest());

        verify(manualLeaveMessageService, never()).assignLeaveMessage(any());
    }

    // ========== POST /api/manual/leave/reply ==========

    @Test
    @DisplayName("回复留言 - 正常流程")
    public void testReply_Success() throws Exception {
        // Given
        leaveMessage.setReplyContent("坐席回复内容");
        leaveMessage.setStatus(1);
        when(manualLeaveMessageService.replyLeaveMessage(any(LeaveMessageReplyRequestDTO.class)))
            .thenReturn(leaveMessage);

        // When & Then
        mockMvc.perform(post("/api/manual/leave/reply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(replyRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.replyContent").value("坐席回复内容"))
            .andExpect(jsonPath("$.status").value(1));

        verify(manualLeaveMessageService, times(1))
            .replyLeaveMessage(any(LeaveMessageReplyRequestDTO.class));
    }

    @Test
    @DisplayName("回复留言 - 参数校验失败")
    public void testReply_ValidationFailed() throws Exception {
        // Given: messageId为空
        replyRequest.setMessageId(null);

        // When & Then
        mockMvc.perform(post("/api/manual/leave/reply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(replyRequest)))
            .andExpect(status().isBadRequest());

        verify(manualLeaveMessageService, never()).replyLeaveMessage(any());
    }

    // ========== POST /api/manual/leave/complete ==========

    @Test
    @DisplayName("完成留言 - 正常流程")
    public void testComplete_Success() throws Exception {
        // Given
        doNothing().when(manualLeaveMessageService).completeLeaveMessage(1L, 999L);

        // When & Then
        mockMvc.perform(post("/api/manual/leave/complete")
                .param("messageId", "1")
                .param("operatorId", "999"))
            .andExpect(status().isOk());

        verify(manualLeaveMessageService, times(1)).completeLeaveMessage(1L, 999L);
    }

    @Test
    @DisplayName("完成留言 - 无operatorId")
    public void testComplete_WithoutOperator() throws Exception {
        // Given
        doNothing().when(manualLeaveMessageService).completeLeaveMessage(eq(1L), isNull());

        // When & Then
        mockMvc.perform(post("/api/manual/leave/complete")
                .param("messageId", "1"))
            .andExpect(status().isOk());

        verify(manualLeaveMessageService, times(1)).completeLeaveMessage(1L, null);
    }

    @Test
    @DisplayName("完成留言 - messageId为空")
    public void testComplete_NullMessageId() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/manual/leave/complete"))
            .andExpect(status().isBadRequest());

        verify(manualLeaveMessageService, never()).completeLeaveMessage(any(), any());
    }

    // ========== GET /api/manual/leave/list ==========

    @Test
    @DisplayName("查询留言列表 - 按userId查询")
    public void testList_ByUserId() throws Exception {
        // Given
        when(manualLeaveMessageService.listLeaveMessages(eq("user_123"), isNull(), isNull(), isNull()))
            .thenReturn(Arrays.asList(leaveMessage));

        // When & Then
        mockMvc.perform(get("/api/manual/leave/list")
                .param("userId", "user_123"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].userId").value("user_123"));

        verify(manualLeaveMessageService, times(1))
            .listLeaveMessages("user_123", null, null, null);
    }

    @Test
    @DisplayName("查询留言列表 - 按agentId查询")
    public void testList_ByAgentId() throws Exception {
        // Given
        when(manualLeaveMessageService.listLeaveMessages(isNull(), eq(100L), isNull(), isNull()))
            .thenReturn(Arrays.asList(leaveMessage));

        // When & Then
        mockMvc.perform(get("/api/manual/leave/list")
                .param("agentId", "100"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());

        verify(manualLeaveMessageService, times(1))
            .listLeaveMessages(null, 100L, null, null);
    }

    @Test
    @DisplayName("查询留言列表 - 按status查询")
    public void testList_ByStatus() throws Exception {
        // Given
        when(manualLeaveMessageService.listLeaveMessages(isNull(), isNull(), eq(0), isNull()))
            .thenReturn(Arrays.asList(leaveMessage));

        // When & Then
        mockMvc.perform(get("/api/manual/leave/list")
                .param("status", "0"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());

        verify(manualLeaveMessageService, times(1))
            .listLeaveMessages(null, null, 0, null);
    }

    @Test
    @DisplayName("查询留言列表 - 按skillGroupId查询")
    public void testList_BySkillGroupId() throws Exception {
        // Given
        when(manualLeaveMessageService.listLeaveMessages(isNull(), isNull(), isNull(), eq(1L)))
            .thenReturn(Arrays.asList(leaveMessage));

        // When & Then
        mockMvc.perform(get("/api/manual/leave/list")
                .param("skillGroupId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());

        verify(manualLeaveMessageService, times(1))
            .listLeaveMessages(null, null, null, 1L);
    }

    @Test
    @DisplayName("查询留言列表 - 无参数查询全部")
    public void testList_All() throws Exception {
        // Given
        when(manualLeaveMessageService.listLeaveMessages(isNull(), isNull(), isNull(), isNull()))
            .thenReturn(Arrays.asList(leaveMessage));

        // When & Then
        mockMvc.perform(get("/api/manual/leave/list"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());

        verify(manualLeaveMessageService, times(1))
            .listLeaveMessages(null, null, null, null);
    }

    @Test
    @DisplayName("查询留言列表 - 空结果")
    public void testList_EmptyResult() throws Exception {
        // Given
        when(manualLeaveMessageService.listLeaveMessages(any(), any(), any(), any()))
            .thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/api/manual/leave/list")
                .param("userId", "user_999"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());
    }
}
