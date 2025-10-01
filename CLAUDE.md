# CLAUDE.md

本文件为 Claude Code (claude.ai/code) 在此代码库中工作时提供指导。

## 项目概述

这是一个使用 Java 8、MySQL 8 和 Redis 5.0 的 Spring Boot 2.3.7.RELEASE 脚手架项目，为构建 RESTful API 提供数据库和缓存集成的基础。

**技术栈：**
- Spring Boot 2.3.7.RELEASE
- Java 8
- MyBatis 2.1.4（数据库操作）
- Druid 1.2.4（连接池）
- Redis（Spring Data Redis with Lettuce）
- MySQL 8

## 构建和开发命令

```bash
# 编译项目（验证无错误）
mvn clean compile

# 运行测试
mvn test

# 打包应用
mvn clean package

# 运行应用（禁止使用 - 用户将手动处理服务重启）
# mvn spring-boot:run
```

**重要提示：** 不要尝试运行或重启应用程序。只执行编译检查。用户将手动处理服务重启。

## 架构说明

### 包结构
- `com.platform.config` - Redis、MyBatis 和 Web MVC 的配置类
- `com.platform.controller` - REST 控制器（所有端点以 `/api` 为前缀，来自 context-path）
- `com.platform.service` - 业务逻辑层
- `com.platform.mapper` - MyBatis Mapper 接口
- `com.platform.entity` - 数据库实体类
- `com.platform.dto` - 数据传输对象
- `com.platform.common` - 共享工具类（Result 封装、GlobalExceptionHandler）

### 配置层次
- `application.yml` - 主配置文件，包含活动配置文件选择
- `application-dev.yml` - 开发环境配置（MySQL: localhost:3306, Redis: localhost:6379）
- `application-prod.yml` - 生产环境配置（使用环境变量）

### API 设计规范
**关键要求：** 所有 API 端点必须从请求体中接收参数，不得在 URL 路径中嵌入参数。禁止在 URL 路径中嵌入参数（例如避免 `/user/{id}`）。应使用 POST 端点并从请求体获取参数。

示例：
```java
// 正确方式
@PostMapping("/user/query")
public Result<User> queryUser(@RequestBody Map<String, Object> request) {
    Long id = (Long) request.get("id");
    // ...
}

// 错误方式 - 禁止使用
@GetMapping("/user/{id}")
public Result<User> getUser(@PathVariable Long id) { }
```

### 响应封装
所有控制器方法应返回 `Result<T>`，提供以下方法：
- `Result.success()` / `Result.success(data)` - 成功操作
- `Result.error(message)` / `Result.error(code, message)` - 错误处理

全局异常处理通过 `GlobalExceptionHandler` 配置。

### 数据库集成
- MyBatis Mapper 接口位于 `com.platform.mapper`
- XML Mapper 文件位于 `src/main/resources/mapper/`
- 数据库初始化脚本：`src/main/resources/sql/init.sql`
- Druid 监控：`/api/druid/*`（用户名: admin，密码: admin）

### Redis 集成
- `RedisService` 提供基本缓存操作（get、set、delete、expire）
- RedisTemplate 使用 Jackson2 JSON 序列化配置
- 字符串键，JSON 值

## Spring Boot 版本限制

本项目使用 Spring Boot 2.3.7.RELEASE（旧版本）。注意事项：
- CORS 配置使用 `allowedOrigins()` 而非 `allowedOriginPatterns()`
- Redis 使用 Jackson2 序列化（不使用 Fastjson2 扩展，后者需要 Spring Boot 3+）
- MyBatis 日志通过 `log-impl: org.apache.ibatis.logging.stdout.StdOutImpl` 配置

## 数据库设置

执行 `src/main/resources/sql/init.sql` 创建数据库和示例用户表。

默认连接（开发环境）：
- 数据库：`cs_platform`
- 主机：localhost:3306
- 用户名：root
- 密码：12345678
