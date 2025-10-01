package tech.yummy.chatbot.domain.manual.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 人工坐席信息实体
 */
@Data
public class Agent implements Serializable {

    private static final long serialVersionUID = -6213049097676999570L;

    private Long id;

    private String agentCode;

    private String userId;

    private String agentName;

    private String nickName;

    private String phone;

    private String email;

    private Integer status;

    private Integer maxConcurrentSession;

    private Date lastOnlineTime;

    private Date lastOfflineTime;

    private String remark;

    private Date createTime;

    private Date modifyTime;
}
