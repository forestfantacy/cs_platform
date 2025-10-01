package tech.yummy.chatbot.dao.manual;

import org.apache.ibatis.annotations.Param;
import tech.yummy.chatbot.domain.manual.entity.LeaveMessage;

import java.util.List;

/**
 * 留言数据访问
 */
public interface LeaveMessageDao {

    int insert(LeaveMessage leaveMessage);

    int update(LeaveMessage leaveMessage);

    LeaveMessage selectById(@Param("id") Long id);

    List<LeaveMessage> selectByCondition(@Param("userId") String userId,
                                         @Param("agentId") Long agentId,
                                         @Param("status") Integer status,
                                         @Param("skillGroupId") Long skillGroupId);
}
