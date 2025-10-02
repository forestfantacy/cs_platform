package tech.yummy.chatbot.base;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

/**
 * 集成测试基类
 * 提供 Spring 容器和数据库环境
 */
@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "classpath:schema.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Transactional
public abstract class BaseIntegrationTest {

    @BeforeEach
    public void setUp() {
        // 测试前置操作
    }
}
