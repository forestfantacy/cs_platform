package tech.yummy.chatbot.service.manual.admin.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.yummy.chatbot.controller.dto.manual.ManualStatsDTO;
import tech.yummy.chatbot.controller.dto.manual.QueueStatusDTO;
import tech.yummy.chatbot.controller.dto.manual.SkillGroupDTO;
import tech.yummy.chatbot.dao.manual.ManualSessionDao;
import tech.yummy.chatbot.domain.manual.entity.Agent;
import tech.yummy.chatbot.service.manual.ManualAgentService;
import tech.yummy.chatbot.service.manual.admin.ManualAdminService;
import tech.yummy.chatbot.service.manual.mqtt.ManualMqttService;
import tech.yummy.chatbot.service.manual.queue.QueueService;

import java.util.List;

/**
 * 管理端服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ManualAdminServiceImpl implements ManualAdminService {

    private final ManualAgentService manualAgentService;
    private final QueueService queueService;
    private final ManualSessionDao manualSessionDao;
    private final ManualMqttService manualMqttService;

    @Override
    public List<Agent> listAgents() {
        return manualAgentService.listAgents();
    }

    @Override
    public List<QueueStatusDTO> listQueues() {
        return queueService.listAllQueueStatus();
    }

    @Override
    public ManualStatsDTO summaryStats() {
        List<Agent> agents = manualAgentService.listAgents();
        int totalAgents = agents.size();
        int onlineAgents = (int) agents.stream()
                .filter(agent -> agent.getStatus() != null && agent.getStatus() == tech.yummy.chatbot.domain.manual.enums.AgentStatus.ONLINE.getCode())
                .count();
        long activeSessions = manualSessionDao.countActiveSessions();
        long waitingSessions = queueService.listAllQueueStatus().stream()
                .mapToLong(status -> status.getWaitingCount() == null ? 0 : status.getWaitingCount())
                .sum();
        ManualStatsDTO statsDTO = new ManualStatsDTO();
        statsDTO.setTotalAgents(totalAgents);
        statsDTO.setOnlineAgents(onlineAgents);
        statsDTO.setActiveSessions(activeSessions);
        statsDTO.setWaitingSessions(waitingSessions);
        return statsDTO;
    }

    @Override
    public void saveSkillGroup(SkillGroupDTO skillGroupDTO) {
        manualAgentService.saveSkillGroup(skillGroupDTO);
    }

    @Override
    public ManualMqttService.MqttStatus mqttStatus() {
        return manualMqttService.status();
    }
}
