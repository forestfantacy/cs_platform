package tech.yummy.chatbot.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import tech.yummy.chatbot.base.BaseServiceTest;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.AgentDTO;
import tech.yummy.chatbot.controller.dto.manual.QueueStatusDTO;
import tech.yummy.chatbot.controller.dto.manual.SkillGroupDTO;
import tech.yummy.chatbot.dao.manual.*;
import tech.yummy.chatbot.domain.manual.entity.Agent;
import tech.yummy.chatbot.domain.manual.entity.AgentWorkStats;
import tech.yummy.chatbot.domain.manual.enums.AgentStatus;
import tech.yummy.chatbot.service.manual.impl.ManualAgentServiceImpl;
import tech.yummy.chatbot.service.manual.status.ManualStatusService;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ManualAgentService 白盒测试
 */
@DisplayName("坐席Service白盒测试")
public class ManualAgentServiceTest extends BaseServiceTest {

    @Mock
    private AgentDao agentDao;

    @Mock
    private AgentSkillGroupDao agentSkillGroupDao;

    @Mock
    private AgentStatusLogDao agentStatusLogDao;

    @Mock
    private SkillGroupDao skillGroupDao;

    @Mock
    private QueueConfigDao queueConfigDao;

    @Mock
    private SessionQueueDao sessionQueueDao;

    @Mock
    private AgentWorkStatsDao agentWorkStatsDao;

    @Mock
    private ManualStatusService manualStatusService;

    @InjectMocks
    private ManualAgentServiceImpl manualAgentService;

    private AgentDTO agentDTO;
    private Agent agent;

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
        agent.setStatus(AgentStatus.OFFLINE.getCode());
        agent.setMaxConcurrentSession(5);
    }

    // ========== registerAgent 测试 ==========

    @Test
    @DisplayName("注册坐席 - 正常流程")
    public void testRegisterAgent_Success() {
        // Given
        when(agentDao.selectByAgentCode("AGENT_001")).thenReturn(null);
        when(agentDao.insert(any(Agent.class))).thenAnswer(invocation -> {
            Agent a = invocation.getArgument(0);
            a.setId(1L);
            return 1;
        });

        // When
        Long agentId = manualAgentService.registerAgent(agentDTO);

        // Then
        assertNotNull(agentId);
        assertEquals(1L, agentId);
        verify(agentDao, times(1)).insert(any(Agent.class));
    }

    @Test
    @DisplayName("注册坐席 - 编号已存在")
    public void testRegisterAgent_CodeExists() {
        // Given
        when(agentDao.selectByAgentCode("AGENT_001")).thenReturn(agent);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> {
            manualAgentService.registerAgent(agentDTO);
        });

        assertTrue(exception.getMessage().contains("坐席编号已存在"));
        verify(agentDao, never()).insert(any());
    }

    @Test
    @DisplayName("注册坐席 - 参数为null")
    public void testRegisterAgent_NullDTO() {
        // When & Then
        assertThrows(BizException.class, () -> {
            manualAgentService.registerAgent(null);
        });
    }

    @Test
    @DisplayName("注册坐席 - AgentCode为null")
    public void testRegisterAgent_NullAgentCode() {
        // Given
        agentDTO.setAgentCode(null);

        // When & Then
        assertThrows(BizException.class, () -> {
            manualAgentService.registerAgent(agentDTO);
        });
    }

    // ========== unregisterAgent 测试 ==========

    @Test
    @DisplayName("注销坐席 - 正常流程")
    public void testUnregisterAgent_Success() {
        // Given
        when(agentDao.selectById(1L)).thenReturn(agent);
        when(agentSkillGroupDao.deleteByAgentId(1L)).thenReturn(1);
        when(agentDao.deleteById(1L)).thenReturn(1);

        // When
        manualAgentService.unregisterAgent(1L);

        // Then
        verify(agentSkillGroupDao, times(1)).deleteByAgentId(1L);
        verify(agentDao, times(1)).deleteById(1L);
        verify(manualStatusService, times(1))
            .updateAgentStatus(eq(1L), eq(AgentStatus.OFFLINE), anyString());
    }

    @Test
    @DisplayName("注销坐席 - 坐席不存在")
    public void testUnregisterAgent_NotFound() {
        // Given
        when(agentDao.selectById(999L)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> {
            manualAgentService.unregisterAgent(999L);
        });

        assertTrue(exception.getMessage().contains("坐席不存在"));
        verify(agentDao, never()).deleteById(any());
    }

    // ========== login 测试 ==========

    @Test
    @DisplayName("坐席登录 - 正常流程")
    public void testLogin_Success() {
        // Given
        when(agentDao.selectById(1L)).thenReturn(agent);
        when(agentDao.updateStatus(anyLong(), anyInt(), any(), any())).thenReturn(1);
        when(agentStatusLogDao.insert(any())).thenReturn(1);

        // When
        manualAgentService.login(1L, "admin");

        // Then
        verify(agentDao, times(1))
            .updateStatus(eq(1L), eq(AgentStatus.ONLINE.getCode()), any(), any());
        verify(agentStatusLogDao, times(1)).insert(any());
        verify(manualStatusService, times(1))
            .updateAgentStatus(eq(1L), eq(AgentStatus.ONLINE), anyString());
    }

    // ========== logout 测试 ==========

    @Test
    @DisplayName("坐席登出 - 正常流程")
    public void testLogout_Success() {
        // Given
        agent.setStatus(AgentStatus.ONLINE.getCode());
        when(agentDao.selectById(1L)).thenReturn(agent);
        when(agentDao.updateStatus(anyLong(), anyInt(), any(), any())).thenReturn(1);
        when(agentStatusLogDao.insert(any())).thenReturn(1);

        // When
        manualAgentService.logout(1L, "admin");

        // Then
        verify(agentDao, times(1))
            .updateStatus(eq(1L), eq(AgentStatus.OFFLINE.getCode()), any(), any());
        verify(agentStatusLogDao, times(1)).insert(any());
    }

    // ========== updateStatus 测试 ==========

    @Test
    @DisplayName("更新状态 - 正常流程")
    public void testUpdateStatus_Success() {
        // Given
        when(agentDao.selectById(1L)).thenReturn(agent);
        when(agentDao.updateStatus(anyLong(), anyInt(), any(), any())).thenReturn(1);
        when(agentStatusLogDao.insert(any())).thenReturn(1);

        // When
        manualAgentService.updateStatus(1L, AgentStatus.BUSY, "处理客户问题", "admin");

        // Then
        verify(agentDao, times(1))
            .updateStatus(eq(1L), eq(AgentStatus.BUSY.getCode()), any(), any());
        verify(agentStatusLogDao, times(1)).insert(any());
        verify(manualStatusService, times(1))
            .updateAgentStatus(eq(1L), eq(AgentStatus.BUSY), eq("处理客户问题"));
    }

    @Test
    @DisplayName("更新状态 - 坐席不存在")
    public void testUpdateStatus_AgentNotFound() {
        // Given
        when(agentDao.selectById(999L)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> {
            manualAgentService.updateStatus(999L, AgentStatus.BUSY, "test", "admin");
        });

        assertTrue(exception.getMessage().contains("坐席不存在"));
        verify(agentDao, never()).updateStatus(anyLong(), anyInt(), any(), any());
    }

    @Test
    @DisplayName("更新状态 - 记录状态日志")
    public void testUpdateStatus_LogRecorded() {
        // Given
        agent.setStatus(AgentStatus.ONLINE.getCode());
        when(agentDao.selectById(1L)).thenReturn(agent);
        when(agentDao.updateStatus(anyLong(), anyInt(), any(), any())).thenReturn(1);
        when(agentStatusLogDao.insert(any())).thenReturn(1);

        // When
        manualAgentService.updateStatus(1L, AgentStatus.BUSY, "test", "admin");

        // Then: 验证日志参数
        verify(agentStatusLogDao, times(1)).insert(argThat(log ->
            log.getAgentId().equals(1L) &&
            log.getFromStatus().equals(AgentStatus.ONLINE.getCode()) &&
            log.getToStatus().equals(AgentStatus.BUSY.getCode())
        ));
    }

    // ========== updateSkillGroups 测试 ==========

    @Test
    @DisplayName("更新技能组 - 正常流程")
    public void testUpdateSkillGroups_Success() {
        // Given
        when(agentDao.selectById(1L)).thenReturn(agent);
        agentDTO.setSkillGroupIds(Arrays.asList(1L, 2L, 3L));

        // When
        manualAgentService.updateSkillGroups(1L, agentDTO);

        // Then
        verify(agentDao, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("更新技能组 - 坐席不存在")
    public void testUpdateSkillGroups_AgentNotFound() {
        // Given
        when(agentDao.selectById(999L)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> {
            manualAgentService.updateSkillGroups(999L, agentDTO);
        });

        assertTrue(exception.getMessage().contains("坐席不存在"));
    }

    // ========== saveSkillGroup 测试 ==========

    @Test
    @DisplayName("保存技能组 - 参数为null")
    public void testSaveSkillGroup_NullDTO() {
        // When & Then
        BizException exception = assertThrows(BizException.class, () -> {
            manualAgentService.saveSkillGroup(null);
        });

        assertTrue(exception.getMessage().contains("技能组信息不能为空"));
    }

    // ========== getAgent 测试 ==========

    @Test
    @DisplayName("获取坐席 - 成功")
    public void testGetAgent_Success() {
        // Given
        when(agentDao.selectById(1L)).thenReturn(agent);

        // When
        Agent result = manualAgentService.getAgent(1L);

        // Then
        assertNotNull(result);
        assertEquals("AGENT_001", result.getAgentCode());
        verify(agentDao, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("获取坐席 - 不存在")
    public void testGetAgent_NotFound() {
        // Given
        when(agentDao.selectById(999L)).thenReturn(null);

        // When & Then
        BizException exception = assertThrows(BizException.class, () -> {
            manualAgentService.getAgent(999L);
        });

        assertTrue(exception.getMessage().contains("坐席不存在"));
    }

    // ========== listAgents 测试 ==========

    @Test
    @DisplayName("获取所有坐席 - 成功")
    public void testListAgents_Success() {
        // Given
        List<Agent> agents = Arrays.asList(agent);
        when(agentDao.selectAll()).thenReturn(agents);

        // When
        List<Agent> result = manualAgentService.listAgents();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(agentDao, times(1)).selectAll();
    }

    @Test
    @DisplayName("获取所有坐席 - 空列表")
    public void testListAgents_Empty() {
        // Given
        when(agentDao.selectAll()).thenReturn(Arrays.asList());

        // When
        List<Agent> result = manualAgentService.listAgents();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== queryWorkStats 测试 ==========

    @Test
    @DisplayName("查询工作统计 - 成功")
    public void testQueryWorkStats_Success() {
        // Given
        LocalDate start = LocalDate.now().minusDays(7);
        LocalDate end = LocalDate.now();
        AgentWorkStats stats = new AgentWorkStats();
        stats.setAgentId(1L);
        List<AgentWorkStats> statsList = Arrays.asList(stats);
        when(agentWorkStatsDao.selectRange(1L, start, end))
            .thenReturn(statsList);

        // When
        List<AgentWorkStats> result = manualAgentService.queryWorkStats(1L, start, end);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(agentWorkStatsDao, times(1))
            .selectRange(1L, start, end);
    }

    @Test
    @DisplayName("查询工作统计 - 无数据")
    public void testQueryWorkStats_Empty() {
        // Given
        LocalDate start = LocalDate.now().minusDays(7);
        LocalDate end = LocalDate.now();
        when(agentWorkStatsDao.selectRange(anyLong(), any(), any()))
            .thenReturn(Arrays.asList());

        // When
        List<AgentWorkStats> result = manualAgentService.queryWorkStats(999L, start, end);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
