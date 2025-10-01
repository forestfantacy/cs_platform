package tech.yummy.chatbot.service.manual.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import tech.yummy.chatbot.common.BizException;
import tech.yummy.chatbot.controller.dto.manual.ManualUserDTO;
import tech.yummy.chatbot.dao.manual.AgentDao;
import tech.yummy.chatbot.dao.manual.AgentSkillGroupDao;
import tech.yummy.chatbot.domain.manual.entity.Agent;
import tech.yummy.chatbot.domain.manual.entity.AgentSkillGroup;
import tech.yummy.chatbot.domain.manual.enums.AgentStatus;
import tech.yummy.chatbot.domain.manual.enums.UserType;
import tech.yummy.chatbot.service.manual.ManualUserService;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 人工客服用户扩展服务实现
 */
@Service
@RequiredArgsConstructor
public class ManualUserServiceImpl implements ManualUserService {

    private final AgentDao agentDao;
    private final AgentSkillGroupDao agentSkillGroupDao;

    @Override
    public UserType determineUserType(String userId) {
        Agent agent = agentDao.selectByUserId(userId);
        return agent == null ? UserType.CUSTOMER : UserType.AGENT;
    }

    @Override
    public ManualUserDTO getUserProfile(String userId) {
        ManualUserDTO dto = new ManualUserDTO();
        dto.setUserId(userId);
        Agent agent = agentDao.selectByUserId(userId);
        if (agent == null) {
            dto.setUserType(UserType.CUSTOMER);
            dto.setSkillGroupIds(Collections.emptyList());
            return dto;
        }

        dto.setUserType(UserType.AGENT);
        dto.setAgentId(agent.getId());
        dto.setUserName(agent.getAgentName());
        List<AgentSkillGroup> relations = agentSkillGroupDao.selectByAgentId(agent.getId());
        if (CollectionUtils.isEmpty(relations)) {
            dto.setSkillGroupIds(Collections.emptyList());
        } else {
            dto.setSkillGroupIds(relations.stream()
                    .filter(Objects::nonNull)
                    .map(AgentSkillGroup::getSkillGroupId)
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    @Override
    public void verifyAgentPermission(String userId) {
        Agent agent = agentDao.selectByUserId(userId);
        if (agent == null) {
            throw new BizException("当前用户不是认证坐席，无法访问坐席接口");
        }
        if (!Objects.equals(agent.getStatus(), AgentStatus.ONLINE.getCode())
                && !Objects.equals(agent.getStatus(), AgentStatus.BUSY.getCode())) {
            throw new BizException("坐席未在线，无法执行该操作");
        }
    }
}
