package tech.yummy.chatbot.dao.manual;

import tech.yummy.chatbot.domain.manual.entity.SessionEvaluation;

/**
 * 会话评价数据访问接口
 */
public interface SessionEvaluationDao {

    int insert(SessionEvaluation evaluation);

    SessionEvaluation selectBySessionId(String sessionId);
}
