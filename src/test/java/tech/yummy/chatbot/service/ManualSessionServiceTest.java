package tech.yummy.chatbot.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import tech.yummy.chatbot.base.BaseServiceTest;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.SessionDTO;
import tech.yummy.chatbot.controller.dto.manual.TransferRequestDTO;
import tech.yummy.chatbot.dao.manual.*;
import tech.yummy.chatbot.domain.manual.entity.*;
import tech.yummy.chatbot.domain.manual.enums.SessionStatus;
import tech.yummy.chatbot.service.manual.impl.ManualSessionServiceImpl;
import tech.yummy.chatbot.service.manual.status.ManualStatusService;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ManualSessionService 白盒测试
 *
 * 测试策略:
 * 1. 正常路径 - 验证业务流程正确执行
 * 2. 异常路径 - 验证参数校验和异常处理
 * 3. 边界条件 - null值、空集合等
 * 4. 业务规则 - 状态转换、数据一致性
 * 5. 依赖交互 - 验证与DAO和其他Service的交互
 */
@DisplayName("会话Service白盒测试")
public class ManualSessionServiceTest extends BaseServiceTest {

    @Mock
    private ManualSessionDao manualSessionDao;

    @Mock
    private SessionQueueDao sessionQueueDao;

    @Mock
    private ManualMessageDao manualMessageDao;

    @Mock
    private SessionTransferDao sessionTransferDao;

    @Mock
    private AgentSkillGroupDao agentSkillGroupDao;

    @Mock
    private ManualStatusService manualStatusService;

    @InjectMocks
    private ManualSessionServiceImpl manualSessionService;

    private SessionDTO sessionDTO;
    private ManualSession manualSession;

    @BeforeEach
    public void setUp() {
        // 准备测试数据
        sessionDTO = new SessionDTO();
        sessionDTO.setSessionId("SESSION_001");
        sessionDTO.setUserId("user_123");
        sessionDTO.setSkillGroupId(1L);
        sessionDTO.setPriority(5);

        manualSession = new ManualSession();
        manualSession.setId(1L);
        manualSession.setSessionId("SESSION_001");
        manualSession.setUserId("user_123");
        manualSession.setSkillGroupId(1L);
        manualSession.setStatus(SessionStatus.QUEUING.getCode());
        manualSession.setStartedAt(new Date());
    }

    // ========== createSession 测试 ==========

    @Test
    @DisplayName("创建会话 - 正常流程")
    public void testCreateSession_Success() {
        // Given: Mock不存在的会话
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(null);
        when(manualSessionDao.insert(any(ManualSession.class))).thenReturn(1);
        when(sessionQueueDao.insert(any(SessionQueue.class))).thenAnswer(invocation -> {
            SessionQueue queue = invocation.getArgument(0);
            queue.setId(1L);
            return 1;
        });

        // When: 创建会话
        ManualSession result = manualSessionService.createSession(sessionDTO);

        // Then: 验证结果和交互
        assertNotNull(result);
        verify(manualSessionDao, times(1)).insert(any(ManualSession.class));
        verify(sessionQueueDao, times(1)).insert(any(SessionQueue.class));
        verify(manualSessionDao, times(1)).update(any(ManualSession.class));
        verify(manualStatusService, times(1))
            .updateSessionStatus(eq("SESSION_001"), eq(SessionStatus.QUEUING));
    }

    @Test
    @DisplayName("创建会话 - 会话已存在则返回")
    public void testCreateSession_AlreadyExists() {
        // Given: Mock已存在的会话
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(manualSession);

        // When: 创建会话
        ManualSession result = manualSessionService.createSession(sessionDTO);

        // Then: 直接返回已存在的会话,不执行插入
        assertNotNull(result);
        assertEquals("SESSION_001", result.getSessionId());
        verify(manualSessionDao, never()).insert(any());
        verify(sessionQueueDao, never()).insert(any());
    }

    @Test
    @DisplayName("创建会话 - SessionDTO为null")
    public void testCreateSession_NullDTO() {
        // When & Then: 验证抛出异常
        BizException exception = assertThrows(BizException.class, () -> {
            manualSessionService.createSession(null);
        });

        assertTrue(exception.getMessage().contains("会话信息不能为空"));
    }

    @Test
    @DisplayName("创建会话 - SessionId为null")
    public void testCreateSession_NullSessionId() {
        // Given: sessionId为null
        sessionDTO.setSessionId(null);

        // When & Then: 验证抛出异常
        BizException exception = assertThrows(BizException.class, () -> {
            manualSessionService.createSession(sessionDTO);
        });

        assertTrue(exception.getMessage().contains("会话信息不能为空"));
    }

    // ========== acceptSession 测试 ==========

    @Test
    @DisplayName("接受会话 - 正常流程")
    public void testAcceptSession_Success() {
        // Given
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(manualSession);
        when(manualSessionDao.update(any(ManualSession.class))).thenReturn(1);
        when(sessionQueueDao.updateStatus(anyString(), anyInt())).thenReturn(1);

        // When
        manualSessionService.acceptSession("SESSION_001", 100L);

        // Then: 验证状态更新和坐席绑定
        verify(manualSessionDao, times(1)).update(any(ManualSession.class));
        verify(sessionQueueDao, times(1)).updateStatus("SESSION_001", 1);
        verify(manualStatusService, times(1))
            .bindSession(eq(100L), eq("SESSION_001"), eq(SessionStatus.IN_PROGRESS));
    }

    @Test
    @DisplayName("接受会话 - 会话不存在")
    public void testAcceptSession_SessionNotFound() {
        // Given: 会话不存在
        when(manualSessionDao.selectBySessionId("NOT_EXIST")).thenReturn(null);

        // When & Then: 验证抛出异常
        BizException exception = assertThrows(BizException.class, () -> {
            manualSessionService.acceptSession("NOT_EXIST", 100L);
        });

        assertTrue(exception.getMessage().contains("会话不存在"));
        verify(manualSessionDao, never()).update(any());
    }

    // ========== updateSessionStatus 测试 ==========

    @Test
    @DisplayName("更新会话状态 - 正常流程")
    public void testUpdateSessionStatus_Success() {
        // Given
        manualSession.setAgentId(100L);
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(manualSession);
        when(manualSessionDao.updateStatus(anyString(), anyInt(), any(), any())).thenReturn(1);

        // When
        manualSessionService.updateSessionStatus("SESSION_001", SessionStatus.IN_PROGRESS);

        // Then
        verify(manualSessionDao, times(1))
            .updateStatus(eq("SESSION_001"), eq(SessionStatus.IN_PROGRESS.getCode()), isNull(), isNull());
        verify(manualStatusService, times(1))
            .bindSession(eq(100L), eq("SESSION_001"), eq(SessionStatus.IN_PROGRESS));
    }

    @Test
    @DisplayName("更新会话状态 - 会话不存在")
    public void testUpdateSessionStatus_SessionNotFound() {
        // Given
        when(manualSessionDao.selectBySessionId("NOT_EXIST")).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> {
            manualSessionService.updateSessionStatus("NOT_EXIST", SessionStatus.IN_PROGRESS);
        });

        assertTrue(exception.getMessage().contains("会话不存在"));
    }

    @Test
    @DisplayName("更新会话状态 - 无坐席绑定")
    public void testUpdateSessionStatus_NoAgentBinding() {
        // Given: 会话没有坐席
        manualSession.setAgentId(null);
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(manualSession);
        when(manualSessionDao.updateStatus(anyString(), anyInt(), any(), any())).thenReturn(1);

        // When
        manualSessionService.updateSessionStatus("SESSION_001", SessionStatus.ENDED);

        // Then: 不应调用bindSession
        verify(manualStatusService, never()).bindSession(anyLong(), anyString(), any());
    }

    // ========== endSession 测试 ==========

    @Test
    @DisplayName("结束会话 - 正常流程")
    public void testEndSession_Success() {
        // Given
        manualSession.setAgentId(100L);
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(manualSession);
        when(manualSessionDao.updateStatus(anyString(), anyInt(), any(), any())).thenReturn(1);
        when(sessionQueueDao.updateStatus(anyString(), anyInt())).thenReturn(1);

        // When
        manualSessionService.endSession("SESSION_001", SessionStatus.ENDED);

        // Then: 验证释放坐席和状态更新
        verify(manualSessionDao, times(1))
            .updateStatus(eq("SESSION_001"), eq(SessionStatus.ENDED.getCode()), isNull(), any(Date.class));
        verify(sessionQueueDao, times(1)).updateStatus("SESSION_001", 2);
        verify(manualStatusService, times(1)).releaseSession(eq(100L), eq("SESSION_001"));
        verify(manualStatusService, times(1))
            .updateSessionStatus(eq("SESSION_001"), eq(SessionStatus.ENDED));
    }

    @Test
    @DisplayName("结束会话 - 默认状态为ENDED")
    public void testEndSession_DefaultStatus() {
        // Given
        manualSession.setAgentId(100L);
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(manualSession);
        when(manualSessionDao.updateStatus(anyString(), anyInt(), any(), any())).thenReturn(1);
        when(sessionQueueDao.updateStatus(anyString(), anyInt())).thenReturn(1);

        // When: 传入null状态
        manualSessionService.endSession("SESSION_001", null);

        // Then: 应使用ENDED状态
        verify(manualSessionDao, times(1))
            .updateStatus(eq("SESSION_001"), eq(SessionStatus.ENDED.getCode()), any(), any());
    }

    // ========== getSessionDetail 测试 ==========

    @Test
    @DisplayName("获取会话详情 - 成功")
    public void testGetSessionDetail_Success() {
        // Given
        when(manualSessionDao.selectBySessionId("SESSION_001")).thenReturn(manualSession);

        // When
        ManualSession result = manualSessionService.getSessionDetail("SESSION_001");

        // Then
        assertNotNull(result);
        assertEquals("SESSION_001", result.getSessionId());
        verify(manualSessionDao, times(1)).selectBySessionId("SESSION_001");
    }

    @Test
    @DisplayName("获取会话详情 - 不存在返回null")
    public void testGetSessionDetail_NotFound() {
        // Given
        when(manualSessionDao.selectBySessionId("NOT_EXIST")).thenReturn(null);

        // When
        ManualSession result = manualSessionService.getSessionDetail("NOT_EXIST");

        // Then
        assertNull(result);
    }

    // ========== listUserSessions 测试 ==========

    @Test
    @DisplayName("查询用户会话列表 - 成功")
    public void testListUserSessions_Success() {
        // Given
        Date startTime = new Date(System.currentTimeMillis() - 86400000);
        Date endTime = new Date();
        List<ManualSession> sessions = Arrays.asList(manualSession);
        when(manualSessionDao.selectHistoryByUser("user_123", startTime, endTime))
            .thenReturn(sessions);

        // When
        List<ManualSession> result = manualSessionService.listUserSessions("user_123", startTime, endTime);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(manualSessionDao, times(1)).selectHistoryByUser("user_123", startTime, endTime);
    }

    @Test
    @DisplayName("查询用户会话列表 - 空结果")
    public void testListUserSessions_Empty() {
        // Given
        when(manualSessionDao.selectHistoryByUser(anyString(), any(), any()))
            .thenReturn(Arrays.asList());

        // When
        List<ManualSession> result = manualSessionService.listUserSessions("user_999", null, null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== listSessionMessages 测试 ==========

    @Test
    @DisplayName("查询会话消息 - 使用默认limit")
    public void testListSessionMessages_DefaultLimit() {
        // Given
        ManualMessage msg = new ManualMessage();
        msg.setMessageId("MSG_001");
        when(manualMessageDao.selectBySessionId("SESSION_001", 100))
            .thenReturn(Arrays.asList(msg));

        // When: limit传入null
        List<ManualMessage> result = manualSessionService.listSessionMessages("SESSION_001", null);

        // Then: 应使用默认值100
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(manualMessageDao, times(1)).selectBySessionId("SESSION_001", 100);
    }

    @Test
    @DisplayName("查询会话消息 - 自定义limit")
    public void testListSessionMessages_CustomLimit() {
        // Given
        when(manualMessageDao.selectBySessionId("SESSION_001", 50))
            .thenReturn(Arrays.asList());

        // When
        manualSessionService.listSessionMessages("SESSION_001", 50);

        // Then
        verify(manualMessageDao, times(1)).selectBySessionId("SESSION_001", 50);
    }

    // ========== listParticipants 测试 ==========

    @Test
    @DisplayName("查询会话参与者 - 成功")
    public void testListParticipants_Success() {
        // Given
        List<String> participants = Arrays.asList("user_123", "agent_001");
        when(manualMessageDao.selectParticipants("SESSION_001")).thenReturn(participants);

        // When
        List<String> result = manualSessionService.listParticipants("SESSION_001");

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("user_123"));
        assertTrue(result.contains("agent_001"));
    }

    // ========== listAgentSessions 测试 ==========

    @Test
    @DisplayName("查询坐席会话列表 - 成功")
    public void testListAgentSessions_Success() {
        // Given
        List<ManualSession> sessions = Arrays.asList(manualSession);
        when(manualSessionDao.selectActiveByAgent(100L)).thenReturn(sessions);

        // When
        List<ManualSession> result = manualSessionService.listAgentSessions(100L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(manualSessionDao, times(1)).selectActiveByAgent(100L);
    }
}
