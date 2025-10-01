package tech.yummy.chatbot.dao.manual;

import org.apache.ibatis.annotations.Param;
import tech.yummy.chatbot.domain.manual.entity.SessionQueue;

import java.util.Date;
import java.util.List;

/**
 * 排队记录数据访问接口
 */
public interface SessionQueueDao {

    int insert(SessionQueue queue);

    int update(SessionQueue queue);

    SessionQueue selectBySessionId(@Param("sessionId") String sessionId);

    List<SessionQueue> selectWaitingBySkillGroup(@Param("skillGroupId") Long skillGroupId,
                                                 @Param("limit") Integer limit);

    int updateStatus(@Param("sessionId") String sessionId,
                     @Param("status") Integer status);

    List<SessionQueue> selectTimeoutQueues(@Param("skillGroupId") Long skillGroupId,
                                           @Param("now") Date now);

    Long countWaitingBySkillGroup(@Param("skillGroupId") Long skillGroupId);
}
