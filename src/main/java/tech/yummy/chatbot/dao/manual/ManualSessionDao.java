package tech.yummy.chatbot.dao.manual;

import org.apache.ibatis.annotations.Param;
import tech.yummy.chatbot.domain.manual.entity.ManualSession;

import java.util.Date;
import java.util.List;

/**
 * 人工会话数据访问接口
 */
public interface ManualSessionDao {

    int insert(ManualSession session);

    int update(ManualSession session);

    ManualSession selectBySessionId(@Param("sessionId") String sessionId);

    List<ManualSession> selectActiveByAgent(@Param("agentId") Long agentId);

    List<ManualSession> selectHistoryByUser(@Param("userId") String userId,
                                            @Param("startTime") Date startTime,
                                            @Param("endTime") Date endTime);

    int updateStatus(@Param("sessionId") String sessionId,
                     @Param("status") Integer status,
                     @Param("acceptedAt") Date acceptedAt,
                     @Param("endedAt") Date endedAt);

    Long countActiveByAgent(@Param("agentId") Long agentId);

    Long countActiveSessions();
}
