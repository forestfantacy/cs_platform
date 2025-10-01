package tech.yummy.chatbot.service.manual;

import tech.yummy.chatbot.controller.dto.manual.AgentDTO;
import tech.yummy.chatbot.controller.dto.manual.QueueStatusDTO;
import tech.yummy.chatbot.controller.dto.manual.SkillGroupDTO;
import tech.yummy.chatbot.domain.manual.entity.Agent;
import tech.yummy.chatbot.domain.manual.entity.AgentWorkStats;
import tech.yummy.chatbot.domain.manual.enums.AgentStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * 坐席核心服务
 */
public interface ManualAgentService {

    Long registerAgent(AgentDTO agentDTO);

    void unregisterAgent(Long agentId);

    void login(Long agentId, String operator);

    void logout(Long agentId, String operator);

    void updateStatus(Long agentId, AgentStatus status, String reason, String operator);

    void updateSkillGroups(Long agentId, AgentDTO agentDTO);

    void saveSkillGroup(SkillGroupDTO skillGroupDTO);

    Agent getAgent(Long agentId);

    List<QueueStatusDTO> getPendingQueues(Long agentId);

    List<Agent> listAgents();

    List<AgentWorkStats> queryWorkStats(Long agentId, LocalDate start, LocalDate end);
}
