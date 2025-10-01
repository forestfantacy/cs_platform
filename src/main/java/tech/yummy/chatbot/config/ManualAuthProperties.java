package tech.yummy.chatbot.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 手动认证相关配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "manual.auth")
public class ManualAuthProperties {

    /** 坐席 token 过期时间（秒） */
    private long agentTokenTtlSeconds = 3600;

    /** 用户 token 过期时间（秒） */
    private long userTokenTtlSeconds = 1800;
}
