package tech.yummy.chatbot.dao.manual;

import tech.yummy.chatbot.domain.manual.entity.SessionTransfer;

import java.util.List;

/**
 * 会话转接记录数据访问接口
 */
public interface SessionTransferDao {

    int insert(SessionTransfer transfer);

    List<SessionTransfer> selectBySessionId(String sessionId);

    SessionTransfer selectById(Long id);

    int update(SessionTransfer transfer);
}
