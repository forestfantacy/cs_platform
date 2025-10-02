# CLAUDE.md

本文件为 Claude Code (claude.ai/code) 在此代码库中工作时提供指导。

## 项目概述

这是一个人工客服系统（Manual Customer Service Platform），使用 Java 8、MySQL 8、Redis 5.0 和 MQTT 构建。系统支持会话管理、队列分配、技能组路由、坐席管理、离线消息、留言管理等功能。

**技术栈：**
- Spring Boot 2.3.7.RELEASE
- Java 8
- MyBatis 2.1.4（数据库操作）
- Druid 1.2.4（数据库连接池）
- Redis（Spring Data Redis with Lettuce，用于缓存和分布式状态管理）
- MySQL 8
- Eclipse Paho MQTT 1.2.5（消息推送）
- Apache Commons Collections4, Lang3, Pool2

## 构建和开发命令

```bash
# 编译项目（验证无错误）
mvn clean compile

# 运行测试
mvn test

# 打包应用
mvn clean package -Dmaven.test.skip=true -P dev
```

**重要提示：** 不要尝试运行或重启应用程序。只执行编译检查。用户将手动处理服务重启。

## 核心架构

### 业务域模型

系统围绕以下核心概念构建：

1. **会话管理（Session）** - `ManualSession`
   - 用户与坐席之间的对话会话
   - 状态：等待、进行中、已结束等
   - 关联队列、坐席、技能组

2. **队列系统（Queue）** - `SessionQueue`
   - 等待分配的会话队列
   - 支持优先级、超时机制
   - 分配策略：轮询、优先级、技能匹配

3. **坐席管理（Agent）** - `Agent`
   - 坐席状态：在线、忙碌、离线、小休等
   - 技能组配置：每个坐席可属于多个技能组
   - 工作统计：会话数、消息数、工作时长

4. **技能组（SkillGroup）**
   - 按业务类型或专长划分坐席
   - 队列路由规则配置
   - 坐席-技能组多对多关系

5. **消息系统（Message）**
   - 在线消息：实时推送
   - 离线消息：存储待发送
   - 消息类型：文本、图片、文件等

6. **留言系统（LeaveMessage）**
   - 非工作时间用户留言
   - 坐席回复管理
   - 状态跟踪

### 包结构

```
tech.yummy.chatbot/
├── common/                      # 公共类
│   ├── BizException.java        # 业务异常
│   ├── Result.java              # 统一响应封装
│   └── GlobalExceptionHandler.java
├── config/                      # 配置类
│   ├── RedisConfig.java
│   ├── WebMvcConfig.java
│   ├── MqttProperties.java
│   └── ManualAuthProperties.java
├── controller/                  # 控制器层
│   ├── HealthController.java
│   └── manual/                  # 人工客服相关控制器
│       ├── ManualSessionController.java    # 会话管理
│       ├── ManualAgentController.java      # 坐席管理
│       ├── ManualQueueController.java      # 队列操作
│       ├── ManualAssignmentController.java # 分配控制
│       ├── ManualStatusController.java     # 状态管理
│       ├── ManualTransferController.java   # 转接管理
│       ├── ManualLeaveMessageController.java # 留言管理
│       ├── ManualMessageController.java    # 消息管理
│       ├── ManualOfflineMessageController.java # 离线消息
│       └── ManualAdminController.java      # 管理后台
├── service/manual/              # 业务逻辑层
│   ├── ManualSessionService.java
│   ├── ManualAgentService.java
│   ├── ManualMessageService.java
│   ├── ManualLeaveMessageService.java
│   ├── ManualOfflineMessageService.java
│   ├── ManualUserService.java
│   ├── auth/                    # 认证服务
│   ├── queue/                   # 队列服务
│   │   ├── QueueService.java
│   │   └── AssignmentService.java
│   ├── status/                  # 状态服务
│   ├── transfer/                # 转接服务
│   ├── mqtt/                    # MQTT 消息推送
│   └── admin/                   # 管理服务
├── dao/manual/                  # MyBatis Mapper 接口
├── domain/manual/               # 领域模型
│   ├── entity/                  # 实体类
│   │   ├── ManualSession.java
│   │   ├── Agent.java
│   │   ├── SessionQueue.java
│   │   ├── SkillGroup.java
│   │   ├── ManualMessage.java
│   │   ├── LeaveMessage.java
│   │   └── ...
│   └── enums/                   # 枚举类
│       ├── SessionStatus.java
│       ├── AgentStatus.java
│       ├── QueueStrategy.java
│       └── ...
├── constant/manual/             # 常量定义
│   └── ManualRedisKeys.java     # Redis 键常量
└── utils/                       # 工具类
    ├── RedisUtils.java
    └── SpringUtils.java
```

### API 设计规范

**关键要求：** 所有 API 端点必须从请求体（`@RequestBody`）中接收参数，禁止在 URL 路径中嵌入参数（如 `@PathVariable`）。

```java
// ✅ 正确方式
@PostMapping("/session/query")
public Result<SessionDTO> querySession(@RequestBody Map<String, Object> request) {
    Long sessionId = (Long) request.get("sessionId");
    // ...
}

// ❌ 错误方式 - 禁止使用
@GetMapping("/session/{id}")
public Result<SessionDTO> getSession(@PathVariable Long id) { }
```

### 响应封装

所有 Controller 方法返回 `Result<T>`：
- `Result.success()` / `Result.success(data)` - 成功响应
- `Result.error(message)` / `Result.error(code, message)` - 错误响应

全局异常通过 `GlobalExceptionHandler` 统一处理，业务异常使用 `BizException`。

### Redis 使用模式

Redis 主要用于：
1. **状态管理** - 坐席在线状态、会话状态
2. **队列存储** - 等待分配的会话队列
3. **分布式锁** - 并发控制
4. **缓存** - 技能组配置、坐席信息

Redis Key 规范见 `ManualRedisKeys` 常量类。

### MQTT 消息推送

系统使用 MQTT 进行实时消息推送：
- 会话消息推送给坐席和用户
- 状态变更通知
- 队列位置更新

配置见 `MqttProperties`。

## 数据库设置

默认连接（开发环境）：
- 数据库：`cs_platform`
- 主机：localhost:3306
- 用户名：root
- 密码：12345678

MyBatis 配置：
- Mapper XML 位置：`classpath:mapper/*.xml`
- 实体包：`tech.yummy.chatbot.dao`
- 驼峰命名转换已启用

Druid 监控面板：`http://localhost:8080/druid`（admin/admin）

## Spring Boot 版本约束

本项目使用 Spring Boot 2.3.7.RELEASE（旧版本），注意以下限制：
- CORS 配置使用 `allowedOrigins()` 而非 `allowedOriginPatterns()`
- Redis 使用 Jackson2 序列化（不使用 Fastjson2 扩展）
- 需要显式添加 `spring-boot-starter-aop`、`commons-pool2` 等依赖

## 关键依赖

- **validation** - `javax.validation.constraints` 用于参数校验
- **commons-collections4** - 集合工具类
- **commons-lang3** - 字符串和对象工具
- **commons-pool2** - Redis 连接池必需
- **paho-mqtt** - MQTT 客户端
