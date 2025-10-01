package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;
import tech.yummy.chatbot.domain.manual.enums.UserType;

import java.util.List;

/**
 * 人工客服用户基础信息
 */
@Data
public class ManualUserDTO {

    private String userId;

    private String userName;

    private UserType userType;

    private Long agentId;

    private List<Long> skillGroupIds;
}
