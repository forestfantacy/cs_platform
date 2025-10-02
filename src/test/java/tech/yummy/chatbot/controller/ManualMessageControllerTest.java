package tech.yummy.chatbot.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import tech.yummy.chatbot.base.BaseControllerTest;
import tech.yummy.chatbot.controller.dto.manual.MessageDTO;
import tech.yummy.chatbot.controller.manual.ManualMessageController;
import tech.yummy.chatbot.domain.manual.entity.ManualMessage;
import tech.yummy.chatbot.service.manual.ManualMessageService;

import java.util.Arrays;
import java.util.Date;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ManualMessageController 集成测试
 */
@WebMvcTest(ManualMessageController.class)
@DisplayName("消息Controller集成测试")
public class ManualMessageControllerTest extends BaseControllerTest {

    @MockBean
    private ManualMessageService manualMessageService;

    private MessageDTO messageDTO;
    private ManualMessage manualMessage;

    @BeforeEach
    public void setUp() {
        messageDTO = new MessageDTO();
        messageDTO.setSessionId("SESSION_001");
        messageDTO.setMessageId("MSG_001");
        messageDTO.setSenderId("user_123");
        messageDTO.setContent("测试消息");

        manualMessage = new ManualMessage();
        manualMessage.setId(1L);
        manualMessage.setMessageId("MSG_001");
        manualMessage.setSessionId("SESSION_001");
        manualMessage.setSenderId("user_123");
        manualMessage.setSenderType(0);
        manualMessage.setContent("测试消息");
        manualMessage.setSentTime(new Date());
    }

    // ========== POST /api/message/send ==========

    @Test
    @DisplayName("发送消息 - 正常流程")
    public void testSendMessage_Success() throws Exception {
        // Given
        when(manualMessageService.sendMessage(any(MessageDTO.class)))
            .thenReturn(manualMessage);

        // When & Then
        mockMvc.perform(post("/api/message/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(messageDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data.messageId").value("MSG_001"))
            .andExpect(jsonPath("$.data.sessionId").value("SESSION_001"))
            .andExpect(jsonPath("$.data.senderType").value(0));

        verify(manualMessageService, times(1)).sendMessage(argThat(msg ->
            msg.getSenderType() != null && msg.getSenderType() == 0
        ));
    }

    @Test
    @DisplayName("发送消息 - 自动设置senderType为0")
    public void testSendMessage_AutoSetSenderType() throws Exception {
        // Given: senderType不传
        messageDTO.setSenderType(null);
        when(manualMessageService.sendMessage(any(MessageDTO.class)))
            .thenReturn(manualMessage);

        // When & Then
        mockMvc.perform(post("/api/message/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(messageDTO)))
            .andExpect(status().isOk());

        verify(manualMessageService, times(1)).sendMessage(argThat(msg ->
            msg.getSenderType() == 0
        ));
    }

    @Test
    @DisplayName("发送消息 - 参数校验失败")
    public void testSendMessage_ValidationFailed() throws Exception {
        // Given: sessionId为空
        messageDTO.setSessionId(null);

        // When & Then
        mockMvc.perform(post("/api/message/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(messageDTO)))
            .andExpect(status().isBadRequest());

        verify(manualMessageService, never()).sendMessage(any());
    }

    @Test
    @DisplayName("发送消息 - content为空")
    public void testSendMessage_EmptyContent() throws Exception {
        // Given: content为空
        messageDTO.setContent(null);

        // When & Then
        mockMvc.perform(post("/api/message/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(messageDTO)))
            .andExpect(status().isBadRequest());

        verify(manualMessageService, never()).sendMessage(any());
    }

    // ========== GET /api/message/history ==========

    @Test
    @DisplayName("查询消息历史 - 成功")
    public void testGetMessageHistory_Success() throws Exception {
        // Given
        when(manualMessageService.listMessages(eq("SESSION_001"), anyInt()))
            .thenReturn(Arrays.asList(manualMessage));

        // When & Then
        mockMvc.perform(get("/api/message/history")
                .param("sessionId", "SESSION_001")
                .param("limit", "50"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data").isArray())
            .andExpect(jsonPath("$.data[0].messageId").value("MSG_001"))
            .andExpect(jsonPath("$.data[0].content").value("测试消息"));

        verify(manualMessageService, times(1)).listMessages("SESSION_001", 50);
    }

    @Test
    @DisplayName("查询消息历史 - 使用默认limit")
    public void testGetMessageHistory_DefaultLimit() throws Exception {
        // Given
        when(manualMessageService.listMessages(eq("SESSION_001"), isNull()))
            .thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/api/message/history")
                .param("sessionId", "SESSION_001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data").isArray());

        verify(manualMessageService, times(1)).listMessages("SESSION_001", null);
    }

    @Test
    @DisplayName("查询消息历史 - 空结果")
    public void testGetMessageHistory_EmptyResult() throws Exception {
        // Given
        when(manualMessageService.listMessages(anyString(), anyInt()))
            .thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/api/message/history")
                .param("sessionId", "SESSION_999")
                .param("limit", "100"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(0))
            .andExpect(jsonPath("$.data").isArray())
            .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("查询消息历史 - sessionId为空")
    public void testGetMessageHistory_MissingSessionId() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/message/history"))
            .andExpect(status().isBadRequest());

        verify(manualMessageService, never()).listMessages(anyString(), any());
    }
}
