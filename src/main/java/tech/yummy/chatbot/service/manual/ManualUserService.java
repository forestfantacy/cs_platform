package tech.yummy.chatbot.service.manual;

import tech.yummy.chatbot.controller.dto.manual.ManualUserDTO;
import tech.yummy.chatbot.domain.manual.enums.UserType;

/**
 * 人工客服用户扩展服务
 */
public interface ManualUserService {

    /**
     * 根据用户ID判断用户类型
     *
     * @param userId 用户ID
     * @return 用户类型
     */
    UserType determineUserType(String userId);

    /**
     * 获取用户基础信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    ManualUserDTO getUserProfile(String userId);

    /**
     * 校验用户是否具备坐席权限
     *
     * @param userId 用户ID
     */
    void verifyAgentPermission(String userId);
}
