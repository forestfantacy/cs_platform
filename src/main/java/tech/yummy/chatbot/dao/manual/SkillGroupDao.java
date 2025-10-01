package tech.yummy.chatbot.dao.manual;

import org.apache.ibatis.annotations.Param;
import tech.yummy.chatbot.domain.manual.entity.SkillGroup;

import java.util.List;

/**
 * 技能组配置数据访问接口
 */
public interface SkillGroupDao {

    int insert(SkillGroup skillGroup);

    int update(SkillGroup skillGroup);

    int deleteById(@Param("id") Long id);

    SkillGroup selectById(@Param("id") Long id);

    SkillGroup selectByCode(@Param("groupCode") String groupCode);

    List<SkillGroup> selectAll();
}
