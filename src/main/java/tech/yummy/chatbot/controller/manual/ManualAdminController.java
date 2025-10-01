package tech.yummy.chatbot.controller.manual;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.yummy.chatbot.controller.dto.manual.ManualStatsDTO;
import tech.yummy.chatbot.controller.dto.manual.QueueStatusDTO;
import tech.yummy.chatbot.controller.dto.manual.SkillGroupDTO;
import tech.yummy.chatbot.domain.manual.entity.Agent;
import tech.yummy.chatbot.service.manual.admin.ManualAdminService;
import tech.yummy.chatbot.service.manual.mqtt.ManualMqttService;

import javax.validation.Valid;
import java.util.List;

/**
 * 管理端控制器
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class ManualAdminController {

    private final ManualAdminService manualAdminService;

    @GetMapping("/agents")
    public List<Agent> agents() {
        return manualAdminService.listAgents();
    }

    @GetMapping("/queues")
    public List<QueueStatusDTO> queues() {
        return manualAdminService.listQueues();
    }

    @GetMapping("/stats")
    public ManualStatsDTO stats() {
        return manualAdminService.summaryStats();
    }

    @PostMapping("/config")
    public void saveConfig(@RequestBody @Valid SkillGroupDTO skillGroupDTO) {
        manualAdminService.saveSkillGroup(skillGroupDTO);
    }

    @GetMapping("/mqtt/status")
    public ManualMqttService.MqttStatus mqttStatus() {
        return manualAdminService.mqttStatus();
    }
}
