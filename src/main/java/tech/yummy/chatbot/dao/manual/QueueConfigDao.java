package tech.yummy.chatbot.dao.manual;

import org.apache.ibatis.annotations.Param;
import tech.yummy.chatbot.domain.manual.entity.QueueConfig;

import java.util.List;

/**
 * 队列配置数据访问接口
 */
public interface QueueConfigDao {

    int insert(QueueConfig config);

    int update(QueueConfig config);

    QueueConfig selectBySkillGroupId(@Param("skillGroupId") Long skillGroupId);

    List<QueueConfig> selectAll();
}
