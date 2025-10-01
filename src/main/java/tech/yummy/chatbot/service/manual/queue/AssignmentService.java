package tech.yummy.chatbot.service.manual.queue;

import tech.yummy.chatbot.controller.dto.manual.AssignmentResultDTO;

/**
 * 队列分配服务
 */
public interface AssignmentService {

    /**
     * 为技能组获取一个待分配会话并尝试指派坐席
     *
     * @param skillGroupId 技能组ID
     * @return 分配结果
     */
    AssignmentResultDTO assignNext(Long skillGroupId);

    /**
     * 指定坐席接管会话
     *
     * @param sessionId 会话ID
     * @param agentId 坐席ID
     * @return 分配结果
     */
    AssignmentResultDTO assignToAgent(String sessionId, Long agentId);

    /**
     * 技能组负载均衡，重新调度待分配会话
     *
     * @param skillGroupId 技能组ID
     */
    void rebalance(Long skillGroupId);
}
