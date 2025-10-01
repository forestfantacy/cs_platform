package tech.yummy.chatbot.dao.manual;

import org.apache.ibatis.annotations.Param;
import tech.yummy.chatbot.domain.manual.entity.Agent;

import java.util.Date;
import java.util.List;

/**
 * 人工坐席数据访问接口
 */
public interface AgentDao {

    int insert(Agent agent);

    int update(Agent agent);

    int deleteById(@Param("id") Long id);

    Agent selectById(@Param("id") Long id);

    Agent selectByAgentCode(@Param("agentCode") String agentCode);

    Agent selectByUserId(@Param("userId") String userId);

    List<Agent> selectByStatus(@Param("status") Integer status);

    List<Agent> selectAll();

    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("lastOnlineTime") Date lastOnlineTime,
                     @Param("lastOfflineTime") Date lastOfflineTime);
}
