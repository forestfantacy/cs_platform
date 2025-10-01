package tech.yummy.chatbot.service.manual.admin;

import tech.yummy.chatbot.controller.dto.manual.ManualStatsDTO;
import tech.yummy.chatbot.controller.dto.manual.QueueStatusDTO;
import tech.yummy.chatbot.controller.dto.manual.SkillGroupDTO;
import tech.yummy.chatbot.domain.manual.entity.Agent;
import tech.yummy.chatbot.service.manual.mqtt.ManualMqttService;

import java.util.List;

/**
 * 管理端服务
 */
public interface ManualAdminService {

    List<Agent> listAgents();

    List<QueueStatusDTO> listQueues();

    ManualStatsDTO summaryStats();

    void saveSkillGroup(SkillGroupDTO skillGroupDTO);

    ManualMqttService.MqttStatus mqttStatus();
}
