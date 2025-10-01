package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

/**
 * 队列入队请求
 */
@Data
public class QueueEnqueueRequestDTO {

    private String sessionId;

    private String userId;

    private Long skillGroupId;

    /**
     * 指定优先级，越大越靠前
     */
    private Integer priority;

    /**
     * 是否为VIP用户
     */
    private Boolean vip;

    /**
     * 是否需要立即分配坐席
     */
    private Boolean preferImmediateAssign;
}
