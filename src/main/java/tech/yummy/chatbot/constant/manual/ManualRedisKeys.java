package tech.yummy.chatbot.constant.manual;

/**
 * 人工客服相关 Redis Key 定义
 */
public final class ManualRedisKeys {

    private static final String QUEUE_WAITING_TEMPLATE = "queue:waiting:%s";
    private static final String QUEUE_STATS_TEMPLATE = "queue:stats:%s";
    private static final String AGENT_STATUS_TEMPLATE = "agent:status:%s";
    private static final String AGENT_SESSION_TEMPLATE = "agent:session:%s";
    private static final String SESSION_INFO_TEMPLATE = "session:info:%s";
    private static final String SESSION_MESSAGES_TEMPLATE = "session:messages:%s";

    public static final String AGENT_ONLINE = "agent:online";

    private ManualRedisKeys() {
    }

    public static String waitingQueueKey(Long skillGroupId) {
        return String.format(QUEUE_WAITING_TEMPLATE, skillGroupId);
    }

    public static String queueStatsKey(Long skillGroupId) {
        return String.format(QUEUE_STATS_TEMPLATE, skillGroupId);
    }

    public static String agentStatusKey(Long agentId) {
        return String.format(AGENT_STATUS_TEMPLATE, agentId);
    }

    public static String agentSessionKey(Long agentId) {
        return String.format(AGENT_SESSION_TEMPLATE, agentId);
    }

    public static String sessionInfoKey(String sessionId) {
        return String.format(SESSION_INFO_TEMPLATE, sessionId);
    }

    public static String sessionMessagesKey(String sessionId) {
        return String.format(SESSION_MESSAGES_TEMPLATE, sessionId);
    }
}
