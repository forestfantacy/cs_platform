package tech.yummy.chatbot.domain.manual.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 排队记录实体
 */
@Data
public class SessionQueue implements Serializable {

    private static final long serialVersionUID = -2659281828566764068L;

    private Long id;

    private String sessionId;

    private String userId;

    private Long skillGroupId;

    private Integer status;

    private Integer priority;

    private Date enqueueTime;

    private Date dequeueTime;

    private Date timeoutTime;

    private String remark;

    private Date createTime;

    private Date modifyTime;
}
