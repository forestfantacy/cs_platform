package tech.yummy.chatbot.dao.manual;

import org.apache.ibatis.annotations.Param;
import tech.yummy.chatbot.domain.manual.entity.ManualMessage;

import java.util.List;

/**
 * 人工坐席消息数据访问接口
 */
public interface ManualMessageDao {

    int insert(ManualMessage message);

    ManualMessage selectByMessageId(@Param("messageId") String messageId);

    Long selectMaxSequence(@Param("sessionId") String sessionId);

    List<ManualMessage> selectBySessionId(@Param("sessionId") String sessionId,
                                          @Param("limit") Integer limit);

    List<ManualMessage> searchByKeyword(@Param("sessionId") String sessionId,
                                        @Param("keyword") String keyword,
                                        @Param("limit") Integer limit);

    List<String> selectParticipants(@Param("sessionId") String sessionId);
}
