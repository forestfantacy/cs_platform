package tech.yummy.chatbot.domain.manual.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 坐席工作统计实体
 */
@Data
public class AgentWorkStats implements Serializable {

    private static final long serialVersionUID = 5950158028990968384L;

    private Long id;

    private Long agentId;

    private LocalDate statsDate;

    private Integer onlineDurationSeconds;

    private Integer sessionCount;

    private Integer messageCount;

    private Integer avgResponseSeconds;

    private Integer firstResponseSeconds;

    private Integer transferInCount;

    private Integer transferOutCount;

    private BigDecimal satisfactionScore;

    private Date createTime;

    private Date modifyTime;
}
