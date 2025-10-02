# 人工坐席系统 MVP 实施计划

## 🎯 项目概述

基于现有 chatbot-service 系统，实现人工坐席最小可用版本(MVP)。核心目标是构建一个能够处理用户咨询、坐席接待、消息收发的基础人工客服系统。

## 📊 现有系统分析

### 技术栈
- **后端**: Java 8 + Spring Boot + joymo-framework
- **数据库**: MySQL + Redis
- **消息**: 计划集成阿里云MQTT
- **现有核心表**: t_message_record, t_session, t_user

### 现有功能
- 用户管理和认证
- 基础消息记录
- Session 管理
- Event tracking

## 🏗️ MVP 架构设计

### 核心组件
1. **坐席管理系统** - 坐席登录、状态管理、技能组分配
2. **队列分配系统** - 用户排队、智能分配、负载均衡
3. **实时消息系统** - 消息收发、MQTT集成、离线处理
4. **会话管理系统** - 会话创建、转接、结束、历史记录
5. **监控统计系统** - 基础指标、日志记录

## 📋 详细任务计划

### 阶段1: 基础架构搭建 (第1-2周)

#### 1.1 数据库设计与实现
- [x] **创建坐席相关表**
    - [x] `t_agent` - 坐席基础信息表
    - [x] `t_agent_skill_group` - 坐席技能组关系表
    - [x] `t_skill_group` - 技能组配置表
    - [x] `t_agent_status_log` - 坐席状态变更日志

- [x] **创建会话管理表**
    - [x] `t_manual_session` - 人工会话主表
    - [x] `t_session_queue` - 排队记录表
    - [x] `t_session_transfer` - 会话转接记录表

- [x] **创建消息相关表**
    - [x] `t_manual_message` - 人工坐席消息表
    - [x] `t_message_offline` - 离线消息表

- [x] **创建配置和统计表**
    - [x] `t_queue_config` - 排队配置表
    - [x] `t_agent_work_stats` - 坐席工作统计表
    - [x] `t_session_evaluation` - 会话评价表

#### 1.2 实体类和基础配置
- [x] **创建实体类 (Entity)**
    - [x] Agent, AgentSkillGroup, SkillGroup
    - [x] ManualSession, SessionQueue, SessionTransfer
    - [x] ManualMessage, MessageOffline
    - [x] QueueConfig, AgentWorkStats, SessionEvaluation

- [x] **创建DTO类**
    - [x] AgentDTO, SessionDTO, MessageDTO
    - [x] QueueStatusDTO, TransferRequestDTO

- [x] **创建枚举类**
    - [x] AgentStatus, SessionStatus, MessageType
    - [x] QueueStrategy, TransferReason

#### 1.3 Redis 数据结构设计
- [x] **设计队列相关结构**
    - [x] `queue:waiting:{skillGroupId}` - 排队队列 (List)
    - [x] `queue:stats:{skillGroupId}` - 队列统计 (Hash)

- [x] **设计坐席相关结构**
    - [x] `agent:online` - 在线坐席集合 (Set)
    - [x] `agent:status:{agentId}` - 坐席状态 (Hash)
    - [x] `agent:session:{agentId}` - 坐席会话映射 (Hash)

- [x] **设计会话相关结构**
    - [x] `session:info:{sessionId}` - 会话信息 (Hash)
    - [x] `session:messages:{sessionId}` - 会话消息缓存 (List)

### 阶段2: 核心服务实现 (第3-4周)

#### 2.1 用户服务扩展
- [x] **扩展用户管理功能**
    - [x] 添加用户类型区分 (普通用户/坐席)
    - [x] 用户基础信息查询接口
    - [x] 用户权限验证机制

#### 2.2 坐席服务 (AgentService)
- [x] **坐席基础管理**
    - [x] 坐席注册/注销功能
    - [x] 坐席登录/登出管理
    - [x] 坐席状态管理 (上线/忙碌/离线/离开)

- [x] **技能组管理**
    - [x] 坐席技能组分配
    - [x] 技能组配置管理
    - [x] 技能组权重和优先级

- [x] **坐席工作台**
    - [x] 获取坐席当前状态
    - [x] 获取待处理会话列表
    - [x] 坐席工作统计查询

#### 2.3 会话服务 (ManualSessionService)
- [x] **会话生命周期管理**
    - [x] 会话创建和初始化
    - [x] 会话状态变更管理
    - [x] 会话结束和清理

- [x] **会话信息管理**
    - [x] 会话详情查询
    - [x] 会话历史记录
    - [x] 会话参与者管理

#### 2.4 消息服务 (ManualMessageService)
- [x] **消息处理核心**
    - [x] 消息发送和接收
    - [x] 消息序列号管理 (保证有序性)
    - [x] 消息幂等性处理

- [x] **消息存储和查询**
    - [x] 消息持久化存储
    - [x] 消息历史查询
    - [x] 消息搜索功能

### 阶段3: 排队与分配系统 (第5-6周)

#### 3.1 队列服务 (QueueService)
- [x] **排队核心逻辑**
    - [x] 用户入队处理
    - [x] 队列位置计算
    - [x] 队列超时处理

- [x] **队列策略实现**
    - [x] FIFO 先进先出策略
    - [x] Priority 优先级策略
    - [x] VIP 用户优先处理

- [x] **队列状态管理**
    - [x] 队列长度统计
    - [x] 等待时间预估
    - [x] 队列状态查询

#### 3.2 分配服务 (AssignmentService)
- [x] **智能分配算法**
    - [x] 基于负载的分配策略
    - [x] 基于技能组的匹配
    - [x] 基于历史服务的分配优化

- [x] **分配执行引擎**
    - [x] 自动分配调度器
    - [x] 分配结果处理
    - [x] 分配失败重试机制

#### 3.3 状态管理服务 (StatusService)
- [x] **实时状态管理**
    - [x] 坐席状态实时更新
    - [x] 会话状态同步
    - [x] 系统状态监控

- [x] **状态变更处理**
    - [x] 状态变更事件发布
    - [x] 状态变更日志记录
    - [x] 异常状态恢复机制

### 阶段4: 高级功能实现 (第7-8周)

#### 4.1 转接服务 (TransferService)
- [x] **会话转接核心**
    - [x] 坐席间转接功能
    - [x] 技能组间转接
    - [x] 转接原因记录

- [x] **转接流程管理**
    - [x] 转接请求处理
    - [x] 转接确认机制
    - [x] 转接历史追踪

#### 4.2 离线消息处理
- [x] **离线消息管理**
    - [x] 离线消息存储
    - [x] 上线后消息推送
    - [x] 离线消息清理策略

- [x] **消息同步机制**
    - [x] 断线重连处理
    - [x] 消息补偿机制
    - [x] 消息去重处理

#### 4.3 留言功能
- [x] **用户留言系统**
    - [x] 非工作时间留言
    - [x] 排队超时留言
    - [x] 留言内容管理

- [x] **留言处理流程**
    - [x] 留言分配给坐席
    - [x] 留言回复管理
    - [x] 留言状态跟踪

### 阶段5: API接口与集成 (第9-10周)

#### 5.1 REST API 接口
- [x] **用户端接口**
    - [x] `POST /api/manual/session/start` - 发起咨询
    - [x] `GET /api/manual/session/status` - 查询会话状态
    - [x] `POST /api/manual/message/send` - 发送消息
    - [x] `GET /api/manual/message/history` - 消息历史
    - [x] `POST /api/manual/session/end` - 结束会话
    - [x] `GET /api/manual/queue/status` - 排队状态查询

- [x] **坐席端接口**
    - [x] `POST /api/agent/login` - 坐席登录
    - [x] `POST /api/agent/status` - 状态变更
    - [x] `GET /api/agent/sessions` - 获取会话列表
    - [x] `POST /api/agent/session/accept` - 接受会话
    - [x] `POST /api/agent/message/send` - 发送消息
    - [x] `POST /api/agent/session/transfer` - 转接会话
    - [x] `POST /api/agent/session/close` - 关闭会话

- [x] **管理端接口**
    - [x] `GET /api/admin/agents` - 坐席列表
    - [x] `GET /api/admin/queues` - 队列状态
    - [x] `GET /api/admin/stats` - 统计数据
    - [x] `POST /api/admin/config` - 配置管理

#### 5.2 MQTT 集成
- [x] **MQTT 配置和连接**
    - [x] 阿里云MQTT连接配置
    - [x] Topic权限设计
    - [x] 连接池管理

- [x] **消息Topic设计**
    - [x] `/user/{userId}/message` - 用户消息接收
    - [x] `/agent/{agentId}/message` - 坐席消息接收
    - [x] `/system/notification` - 系统通知
    - [x] `/queue/status` - 队列状态更新

- [x] **实时消息处理**
    - [x] 消息发布到MQTT
    - [x] MQTT消息订阅处理
    - [x] 消息重试和确认机制

#### 5.3 认证授权集成
- [x] **权限控制**
    - [x] 基于现有认证体系扩展
    - [x] 坐席权限验证
    - [x] API访问控制

- [x] **Session管理**
    - [x] 与现有Session系统集成
    - [x] 坐席登录状态管理
    - [x] Token有效期控制

### 阶段6: 监控与优化 (第11-12周)

#### 6.1 监控指标
- [ ] **业务指标监控**
    - [ ] 在线坐席数量
    - [ ] 排队用户数量
    - [ ] 平均等待时间
    - [ ] 会话处理时长
    - [ ] 消息发送成功率

- [ ] **技术指标监控**
    - [ ] 接口响应时间
    - [ ] Redis连接状态
    - [ ] MQTT连接状态
    - [ ] 数据库性能指标

#### 6.2 日志和审计
- [ ] **操作日志**
    - [ ] 坐席操作日志
    - [ ] 用户行为日志
    - [ ] 系统异常日志

- [ ] **审计追踪**
    - [ ] 会话完整记录
    - [ ] 敏感操作审计
    - [ ] 数据变更追踪

#### 6.3 性能优化
- [ ] **数据库优化**
    - [ ] 索引优化
    - [ ] 查询性能调优
    - [ ] 分库分表准备

- [ ] **缓存优化**
    - [ ] Redis缓存策略
    - [ ] 缓存命中率优化
    - [ ] 缓存一致性保证

- [ ] **并发优化**
    - [ ] 线程池配置优化
    - [ ] 锁机制优化
    - [ ] 异步处理优化

## 🔧 技术实现要点

### 数据一致性保证
- 使用Redis Lua脚本保证原子操作
- 基于seq递增保证消息有序性
- 幂等性处理防止重复操作

### 高可用设计
- 服务无状态设计，支持水平扩展
- Redis集群部署，支持故障转移
- MQTT断线重连和消息缓存

### 性能目标
- 支持1000+并发用户
- 消息延迟 < 100ms
- 接口响应时间 < 200ms
- 系统可用性 > 99.9%

## ⚠️ 风险评估与应对

### 技术风险
1. **MQTT集成复杂度高**
    - 应对: 分阶段实现，先实现基础功能
    - 备选: HTTP长轮询作为降级方案

2. **分布式一致性问题**
    - 应对: 使用Redis分布式锁
    - 监控: 数据一致性检查脚本

3. **性能瓶颈**
    - 应对: 压力测试和性能监控
    - 优化: 数据库索引和缓存策略

### 业务风险
1. **需求变更频繁**
    - 应对: 模块化设计，便于扩展
    - 沟通: 定期需求评审

2. **数据迁移复杂**
    - 应对: 制定详细迁移方案
    - 测试: 生产环境数据模拟

## 📊 验收标准

### 功能完整性
- [ ] 用户能正常发起咨询并排队
- [ ] 坐席能正常接收和处理会话
- [ ] 消息收发功能正常
- [ ] 会话转接功能正常
- [ ] 离线消息处理正常

### 性能指标
- [ ] 并发用户数达到1000+
- [ ] 消息延迟 < 100ms
- [ ] 接口响应时间 < 200ms
- [ ] 系统CPU使用率 < 70%
- [ ] 内存使用率 < 80%

### 质量标准
- [ ] 代码覆盖率 > 80%
- [ ] 代码静态检查通过
- [ ] 安全测试通过
- [ ] 压力测试通过

## 🚀 部署计划

### 环境准备
- [ ] 开发环境搭建
- [ ] 测试环境配置
- [ ] 生产环境准备

### 发布策略
- [ ] 灰度发布方案
- [ ] 回滚方案准备
- [ ] 监控报警配置

### 培训计划
- [ ] 开发团队技术培训
- [ ] 运营团队使用培训
- [ ] 客服团队操作培训

---

**预计总工期**: 12周
**核心开发人员**: 2-3人
**项目里程碑**: 每2周一个阶段评审
**风险等级**: 中等（主要是MQTT集成和性能优化）
