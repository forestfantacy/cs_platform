package tech.yummy.chatbot.service.manual.queue;

import tech.yummy.chatbot.controller.dto.manual.QueueEnqueueRequestDTO;
import tech.yummy.chatbot.controller.dto.manual.QueueStatusDTO;

/**
 * 排队服务
 */
public interface QueueService {

    /**
     * 用户入队
     *
     * @param request 请求参数
     * @return 当前队列状态
     */
    QueueStatusDTO enqueue(QueueEnqueueRequestDTO request);

    /**
     * 取消排队
     *
     * @param sessionId 会话ID
     */
    void cancel(String sessionId);

    /**
     * 计算排队位置
     *
     * @param sessionId 会话ID
     * @return 排队位置 (1基)
     */
    int getPosition(String sessionId);

    /**
     * 处理超时排队请求
     *
     * @param skillGroupId 技能组ID
     */
    void markTimeouts(Long skillGroupId);

    /**
     * 获取队列状态快照
     *
     * @param skillGroupId 技能组ID
     * @return 队列状态
     */
    QueueStatusDTO getQueueStatus(Long skillGroupId);

    /**
     * 获取所有技能组队列状态
     *
     * @return 队列状态集合
     */
    java.util.List<QueueStatusDTO> listAllQueueStatus();
}
