package tech.yummy.chatbot.config;

import org.springframework.boot.test.context.TestConfiguration;

/**
 * 测试用配置类
 * 注意: Embedded Redis 可能在某些环境下有兼容性问题
 * 如果测试时 Redis 相关功能报错,可以跳过 Redis 测试或使用 Mock
 */
@TestConfiguration
public class TestRedisConfiguration {
    // 简化配置,使用 Spring Boot Test 的自动配置
}
