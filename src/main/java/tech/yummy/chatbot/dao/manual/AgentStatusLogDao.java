package tech.yummy.chatbot.dao.manual;

import tech.yummy.chatbot.domain.manual.entity.AgentStatusLog;

/**
 * 坐席状态日志数据访问接口
 */
public interface AgentStatusLogDao {

    int insert(AgentStatusLog log);
}
