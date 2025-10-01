package tech.yummy.chatbot.domain.manual.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 排队配置实体
 */
@Data
public class QueueConfig implements Serializable {

    private static final long serialVersionUID = -1699321448359328388L;

    private Long id;

    private Long skillGroupId;

    private Integer queueStrategy;

    private Integer maxQueueSize;

    private Integer maxWaitSeconds;

    private Integer highPriorityThreshold;

    private Boolean vipQueueEnabled;

    private String description;

    private Date createTime;

    private Date modifyTime;
}
