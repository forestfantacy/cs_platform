package tech.yummy.chatbot.dao.manual;

import org.apache.ibatis.annotations.Param;
import tech.yummy.chatbot.domain.manual.entity.MessageOffline;

import java.util.List;

/**
 * 离线消息数据访问接口
 */
public interface MessageOfflineDao {

    int insert(MessageOffline messageOffline);

    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("retryTimes") Integer retryTimes);

    List<MessageOffline> selectPendingByAgent(@Param("agentId") Long agentId,
                                              @Param("limit") Integer limit);

    MessageOffline selectById(@Param("id") Long id);

    List<MessageOffline> selectBySession(@Param("sessionId") String sessionId,
                                         @Param("status") Integer status);
}
