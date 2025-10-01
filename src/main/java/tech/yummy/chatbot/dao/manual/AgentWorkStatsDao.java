package tech.yummy.chatbot.dao.manual;

import org.apache.ibatis.annotations.Param;
import tech.yummy.chatbot.domain.manual.entity.AgentWorkStats;

import java.time.LocalDate;
import java.util.List;

/**
 * 坐席工作统计数据访问接口
 */
public interface AgentWorkStatsDao {

    int upsert(AgentWorkStats stats);

    AgentWorkStats selectByAgentAndDate(@Param("agentId") Long agentId,
                                        @Param("statsDate") LocalDate statsDate);

    List<AgentWorkStats> selectRange(@Param("agentId") Long agentId,
                                     @Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate);
}
