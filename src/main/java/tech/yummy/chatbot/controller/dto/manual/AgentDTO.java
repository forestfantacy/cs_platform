package tech.yummy.chatbot.controller.dto.manual;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 坐席信息对外传输对象
 */
@Data
public class AgentDTO {

    private Long id;

    private String agentCode;

    private String userId;

    private String agentName;

    private String nickName;

    private String phone;

    private String email;

    private Integer status;

    private Integer maxConcurrentSession;

    /**
     * 兼容老版本使用，仅包含技能组ID集合
     */
    private List<Long> skillGroupIds;

    /**
     * 技能组配置 (包含优先级与权重)
     */
    private List<AgentSkillConfigDTO> skillGroupConfigs;

    private Date lastOnlineTime;

    private Date lastOfflineTime;

    private String remark;
}
