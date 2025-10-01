package tech.yummy.chatbot.dao.manual;

import org.apache.ibatis.annotations.Param;
import tech.yummy.chatbot.domain.manual.entity.AgentSkillGroup;

import java.util.List;

/**
 * 坐席技能组关联数据访问接口
 */
public interface AgentSkillGroupDao {

    int insertBatch(@Param("list") List<AgentSkillGroup> list);

    int deleteByAgentId(@Param("agentId") Long agentId);

    List<AgentSkillGroup> selectByAgentId(@Param("agentId") Long agentId);

    List<AgentSkillGroup> selectBySkillGroupId(@Param("skillGroupId") Long skillGroupId);
}
