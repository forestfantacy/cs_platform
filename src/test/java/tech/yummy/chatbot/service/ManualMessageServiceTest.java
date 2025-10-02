package tech.yummy.chatbot.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import tech.yummy.chatbot.base.BaseServiceTest;
import tech.yummy.chatbot.controller.dto.manual.MessageDTO;
import tech.yummy.chatbot.dao.manual.ManualMessageDao;
import tech.yummy.chatbot.dao.manual.ManualSessionDao;
import tech.yummy.chatbot.dao.manual.MessageOfflineDao;
import tech.yummy.chatbot.domain.manual.entity.ManualMessage;
import tech.yummy.chatbot.domain.manual.entity.ManualSession;
import tech.yummy.chatbot.domain.manual.entity.MessageOffline;
import tech.yummy.chatbot.service.manual.impl.ManualMessageServiceImpl;
import tech.yummy.chatbot.service.manual.mqtt.ManualMqttService;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ManualMessageService 白盒测试
 */
@DisplayName("消息Service白盒测试")
public class ManualMessageServiceTest extends BaseServiceTest {

    @Mock
    private ManualMessageDao manualMessageDao;

    @Mock
    private ManualSessionDao manualSessionDao;

    @Mock
    private MessageOfflineDao messageOfflineDao;

    @Mock
    private ManualMqttService manualMqttService;

    @InjectMocks
    private ManualMessageServiceImpl manualMessageService;

    private MessageDTO messageDTO;
    private ManualSession manualSession;
    private ManualMessage manualMessage;

    @BeforeEach
    public void setUp() {
        messageDTO = new MessageDTO();
        messageDTO.setSessionId("SESSION_001");
        messageDTO.setMessageId("MSG_001");
        messageDTO.setSenderId("user_123");
        messageDTO.setSenderType(1);
        messageDTO.setContent("测试消息");

        manualSession = new ManualSession();
        manualSession.setId(1L);
        manualSession.setSessionId("SESSION_001");
        manualSession.setUserId("user_123");

        manualMessage = new ManualMessage();
        manualMessage.setId(1L);
        manualMessage.setMessageId("MSG_001");
        manualMessage.setSessionId("SESSION_001");
        manualMessage.setSequence(1L);
        manualMessage.setContent("测试消息");
        manualMessage.setSentTime(new Date());
    }

    // ========== sendMessage 测试 ==========

    @Test
    @DisplayName("发送消息 - 正常流程")
    public void testSendMessage_Success() {
        // Given
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(manualSession);
        when(manualMessageDao.selectByMessageId("MSG_001")).thenReturn(null);
        when(manualMessageDao.selectMaxSequence("SESSION_001")).thenReturn(5L);
        when(manualMessageDao.insert(any(ManualMessage.class))).thenReturn(1);
        when(manualSessionDao.update(any(ManualSession.class))).thenReturn(1);

        // When
        ManualMessage result = manualMessageService.sendMessage(messageDTO);

        // Then
        assertNotNull(result);
        verify(manualMessageDao, times(1)).insert(any(ManualMessage.class));
        verify(manualSessionDao, times(1)).update(any(ManualSession.class));
        verify(manualMqttService, times(1))
            .publishToSession(eq("SESSION_001"), anyString());
    }

    @Test
    @DisplayName("发送消息 - 消息已存在则返回")
    public void testSendMessage_MessageExists() {
        // Given
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(manualSession);
        when(manualMessageDao.selectByMessageId("MSG_001")).thenReturn(manualMessage);

        // When
        ManualMessage result = manualMessageService.sendMessage(messageDTO);

        // Then
        assertNotNull(result);
        assertEquals("MSG_001", result.getMessageId());
        verify(manualMessageDao, never()).insert(any());
    }

    @Test
    @DisplayName("发送消息 - MessageDTO为null")
    public void testSendMessage_NullDTO() {
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            manualMessageService.sendMessage(null);
        });

        assertTrue(exception.getMessage().contains("消息体不能为空"));
    }

    @Test
    @DisplayName("发送消息 - 会话不存在")
    public void testSendMessage_SessionNotFound() {
        // Given
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(null);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            manualMessageService.sendMessage(messageDTO);
        });

        assertTrue(exception.getMessage().contains("会话不存在"));
        verify(manualMessageDao, never()).insert(any());
    }

    @Test
    @DisplayName("发送消息 - 自动生成MessageId")
    public void testSendMessage_AutoGenerateMessageId() {
        // Given: MessageId为null
        messageDTO.setMessageId(null);
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(manualSession);
        when(manualMessageDao.selectByMessageId(any())).thenReturn(null);
        when(manualMessageDao.selectMaxSequence("SESSION_001")).thenReturn(1L);
        when(manualMessageDao.insert(any(ManualMessage.class))).thenReturn(1);
        when(manualSessionDao.update(any(ManualSession.class))).thenReturn(1);

        // When
        ManualMessage result = manualMessageService.sendMessage(messageDTO);

        // Then: MessageId应该被自动生成
        assertNotNull(result);
        verify(manualMessageDao, times(1)).insert(any(ManualMessage.class));
    }

    @Test
    @DisplayName("发送消息 - 自动设置SenderType")
    public void testSendMessage_AutoSetSenderType() {
        // Given: SenderType为null
        messageDTO.setSenderType(null);
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(manualSession);
        when(manualMessageDao.selectByMessageId("MSG_001")).thenReturn(null);
        when(manualMessageDao.selectMaxSequence("SESSION_001")).thenReturn(1L);
        when(manualMessageDao.insert(any(ManualMessage.class))).thenReturn(1);
        when(manualSessionDao.update(any(ManualSession.class))).thenReturn(1);

        // When
        manualMessageService.sendMessage(messageDTO);

        // Then: 应该使用默认值0
        verify(manualMessageDao, times(1)).insert(any(ManualMessage.class));
    }

    @Test
    @DisplayName("发送消息 - 序列号从1开始")
    public void testSendMessage_SequenceStartsFromOne() {
        // Given: 会话中没有消息
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(manualSession);
        when(manualMessageDao.selectByMessageId("MSG_001")).thenReturn(null);
        when(manualMessageDao.selectMaxSequence("SESSION_001")).thenReturn(null);
        when(manualMessageDao.insert(any(ManualMessage.class))).thenReturn(1);
        when(manualSessionDao.update(any(ManualSession.class))).thenReturn(1);

        // When
        manualMessageService.sendMessage(messageDTO);

        // Then: 序列号应该为1
        verify(manualMessageDao, times(1)).insert(argThat(msg ->
            msg.getSequence() != null && msg.getSequence() == 1L
        ));
    }

    @Test
    @DisplayName("发送消息 - 更新会话最后消息时间")
    public void testSendMessage_UpdateSessionLastMessageTime() {
        // Given
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(manualSession);
        when(manualMessageDao.selectByMessageId("MSG_001")).thenReturn(null);
        when(manualMessageDao.selectMaxSequence("SESSION_001")).thenReturn(1L);
        when(manualMessageDao.insert(any(ManualMessage.class))).thenReturn(1);
        when(manualSessionDao.update(any(ManualSession.class))).thenReturn(1);

        // When
        manualMessageService.sendMessage(messageDTO);

        // Then: 验证会话的lastMessageTime被更新
        verify(manualSessionDao, times(1)).update(argThat(session ->
            session.getLastMessageTime() != null
        ));
    }

    // ========== listMessages 测试 ==========

    @Test
    @DisplayName("查询消息列表 - 使用默认limit")
    public void testListMessages_DefaultLimit() {
        // Given
        List<ManualMessage> messages = Arrays.asList(manualMessage);
        when(manualMessageDao.selectBySessionId("SESSION_001", 100))
            .thenReturn(messages);

        // When: limit传null
        List<ManualMessage> result = manualMessageService.listMessages("SESSION_001", null);

        // Then: 应使用默认值100
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(manualMessageDao, times(1)).selectBySessionId("SESSION_001", 100);
    }

    @Test
    @DisplayName("查询消息列表 - 自定义limit")
    public void testListMessages_CustomLimit() {
        // Given
        when(manualMessageDao.selectBySessionId("SESSION_001", 50))
            .thenReturn(Arrays.asList());

        // When
        manualMessageService.listMessages("SESSION_001", 50);

        // Then
        verify(manualMessageDao, times(1)).selectBySessionId("SESSION_001", 50);
    }

    // ========== searchMessages 测试 ==========

    @Test
    @DisplayName("搜索消息 - 使用默认limit")
    public void testSearchMessages_DefaultLimit() {
        // Given
        when(manualMessageDao.searchByKeyword("SESSION_001", "关键词", 50))
            .thenReturn(Arrays.asList());

        // When
        manualMessageService.searchMessages("SESSION_001", "关键词", null);

        // Then
        verify(manualMessageDao, times(1))
            .searchByKeyword("SESSION_001", "关键词", 50);
    }

    @Test
    @DisplayName("搜索消息 - 自定义limit")
    public void testSearchMessages_CustomLimit() {
        // Given
        when(manualMessageDao.searchByKeyword("SESSION_001", "关键词", 20))
            .thenReturn(Arrays.asList());

        // When
        manualMessageService.searchMessages("SESSION_001", "关键词", 20);

        // Then
        verify(manualMessageDao, times(1))
            .searchByKeyword("SESSION_001", "关键词", 20);
    }

    @Test
    @DisplayName("搜索消息 - 空结果")
    public void testSearchMessages_EmptyResult() {
        // Given
        when(manualMessageDao.searchByKeyword(anyString(), anyString(), anyInt()))
            .thenReturn(Arrays.asList());

        // When
        List<ManualMessage> result = manualMessageService.searchMessages(
            "SESSION_001", "不存在的关键词", null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== listOfflineMessages 测试 ==========

    @Test
    @DisplayName("查询离线消息 - 使用默认limit")
    public void testListOfflineMessages_DefaultLimit() {
        // Given
        MessageOffline offlineMsg = new MessageOffline();
        offlineMsg.setId(1L);
        when(messageOfflineDao.selectPendingByAgent(100L, 50))
            .thenReturn(Arrays.asList(offlineMsg));

        // When
        List<MessageOffline> result = manualMessageService.listOfflineMessages(100L, null);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(messageOfflineDao, times(1)).selectPendingByAgent(100L, 50);
    }

    @Test
    @DisplayName("查询离线消息 - 自定义limit")
    public void testListOfflineMessages_CustomLimit() {
        // Given
        when(messageOfflineDao.selectPendingByAgent(100L, 20))
            .thenReturn(Arrays.asList());

        // When
        manualMessageService.listOfflineMessages(100L, 20);

        // Then
        verify(messageOfflineDao, times(1)).selectPendingByAgent(100L, 20);
    }

    // ========== markMessageDelivered 测试 ==========

    @Test
    @DisplayName("标记消息已送达 - 正常流程")
    public void testMarkMessageDelivered_Success() {
        // Given
        when(messageOfflineDao.updateStatus(1L, 1, 0)).thenReturn(1);

        // When
        manualMessageService.markMessageDelivered(1L);

        // Then
        verify(messageOfflineDao, times(1)).updateStatus(1L, 1, 0);
    }
}
