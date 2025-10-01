package tech.yummy.chatbot.service.manual.auth;

/**
 * 手动认证服务
 */
public interface ManualAuthService {

    String issueAgentToken(Long agentId);

    Long validateAgentToken(String token);

    void invalidateAgentToken(String token);
}
