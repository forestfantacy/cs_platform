-- 创建数据库
CREATE DATABASE IF NOT EXISTS cs_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE cs_platform;

-- 人工坐席相关的表

-- 1) 用户表（终端用户）
CREATE TABLE `t_users` (
   `id` bigint NOT NULL AUTO_INCREMENT COMMENT '内部主键',
   `ent_id` bigint NOT NULL DEFAULT 1 COMMENT '企业/租户ID，当前单租可固定为1，预留多租',
   `uid` varchar(64) NOT NULL COMMENT '业务侧用户唯一ID（登录态映射，如手机号注册的UID）',
   `mobile` varchar(32) DEFAULT NULL COMMENT '手机号（如有），建议加密/脱敏存储',
   `nick` varchar(128) DEFAULT NULL COMMENT '昵称',
   `vip_level` int NOT NULL DEFAULT 0 COMMENT 'VIP 等级，用于排队优先级',
   `ext_json` json DEFAULT NULL COMMENT '扩展字段（标签、来源渠道等）',
   `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
   `modify_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
   PRIMARY KEY (`id`),
    -- 同一企业下唯一
   UNIQUE KEY `uk_users_uid` (`ent_id`, `uid`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '终端用户';

-- 2) 坐席（客服）
CREATE TABLE `t_agents` (
     `id` bigint NOT NULL AUTO_INCREMENT COMMENT '内部主键',
     `ent_id` bigint NOT NULL DEFAULT 1 COMMENT '企业/租户ID',
     `agent_id` varchar(64) NOT NULL COMMENT '坐席唯一ID（登录账号或工号）',
     `name` varchar(64) NOT NULL COMMENT '坐席姓名',
     `skill_group_id` bigint NOT NULL COMMENT '主技能组ID（逻辑外键：skill_groups.id）',
     `max_load` int NOT NULL DEFAULT 5 COMMENT '最大同时会话数，默认5',
     `status` enum('online','busy','offline') NOT NULL DEFAULT 'offline' COMMENT '当前在线状态',
     `last_online_at` timestamp(3) DEFAULT NULL COMMENT '最近上线时间',
     `ext_json` json DEFAULT NULL COMMENT '扩展信息',
     `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
     `modify_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
     PRIMARY KEY (`id`),
     UNIQUE KEY `uk_agents_id` (`ent_id`, `agent_id`),
     KEY `idx_agents_group` (`ent_id`, `skill_group_id`, `status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '坐席账号';

-- 3) 技能组
CREATE TABLE `t_skill_groups` (
   `id` bigint NOT NULL AUTO_INCREMENT COMMENT '内部主键',
   `ent_id` bigint NOT NULL DEFAULT 1 COMMENT '企业/租户ID',
   `name` varchar(64) NOT NULL COMMENT '技能组名称',
   `routing_policy` enum('least_load','round_robin','weight') NOT NULL DEFAULT 'least_load' COMMENT '分配策略',
   `queue_policy` enum('fifo','priority','vip') NOT NULL DEFAULT 'fifo' COMMENT '排队策略',
   `ext_json` json DEFAULT NULL COMMENT '扩展信息',
   `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
   `modify_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
   PRIMARY KEY (`id`),
   UNIQUE KEY `uk_sg_name` (`ent_id`, `name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '技能组';

-- 4) 坐席-技能（多技能/权重）
CREATE TABLE `t_agent_skills` (
   `id` bigint NOT NULL AUTO_INCREMENT COMMENT '内部主键',
   `ent_id` bigint NOT NULL DEFAULT 1 COMMENT '企业/租户ID',
   `agent_id` varchar(64) NOT NULL COMMENT '逻辑外键：agents.agent_id',
   `skill_group_id` bigint NOT NULL COMMENT '逻辑外键：skill_groups.id',
   `weight` int NOT NULL DEFAULT 100 COMMENT '权重，用于路由择优',
   `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
   PRIMARY KEY (`id`),
   UNIQUE KEY `uk_agent_skill` (`ent_id`, `agent_id`, `skill_group_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '坐席技能';

-- 5) 会话
CREATE TABLE `t_conversations` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '内部主键',
    `ent_id` bigint NOT NULL DEFAULT 1 COMMENT '企业/租户ID',
    `conv_id` varchar(64) NOT NULL COMMENT '会话业务ID（服务端生成：c_xxx）',
    `user_id` bigint NOT NULL COMMENT '逻辑外键：users.id',
    `current_agent_id` bigint DEFAULT NULL COMMENT '当前承接的坐席（逻辑外键：agents.id），转接会更新',
    `skill_group_id` bigint NOT NULL COMMENT '技能组ID',
    `state` enum('queueing','ongoing','pending_transfer','closed','closed_by_leave') NOT NULL DEFAULT 'queueing' COMMENT '会话状态',
    `priority` int NOT NULL DEFAULT 0 COMMENT '排队/分配优先级（数值越小越优先）',
    `created_by` enum('user','agent','system') NOT NULL DEFAULT 'user' COMMENT '创建主体',
    `closed_reason` varchar(128) DEFAULT NULL COMMENT '关闭原因（转接完成、用户离开、留言等）',
    `last_msg_seq` bigint NOT NULL DEFAULT 0 COMMENT '最新消息序号（会话内单调递增）',
    `last_msg_at` timestamp(3) DEFAULT NULL COMMENT '最新消息时间',
    `ext_json` json DEFAULT NULL COMMENT '扩展信息',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `modify_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_conv_id` (`ent_id`, `conv_id`),
    KEY `idx_conv_user` (`ent_id`, `user_id`, `state`),
    KEY `idx_conv_agent` (`ent_id`, `current_agent_id`, `state`),
    KEY `idx_conv_group` (`ent_id`, `skill_group_id`, `state`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '会话';

-- 6) 排队票据（进入队列时创建）
CREATE TABLE `t_queue_tickets` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '内部主键',
    `ent_id` bigint NOT NULL DEFAULT 1 COMMENT '企业/租户ID',
    `ticket_id` varchar(64) NOT NULL COMMENT '排队票据ID（q_xxx）',
    `user_id` bigint NOT NULL COMMENT '用户ID（逻辑外键：users.id）',
    `skill_group_id` bigint NOT NULL COMMENT '技能组ID',
    `priority` int NOT NULL DEFAULT 0 COMMENT '排队优先级，越小越优先',
    `state` enum('waiting','canceled','expired','assigned') NOT NULL DEFAULT 'waiting' COMMENT '排队状态',
    `enqueue_at` timestamp(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '进入队列时间',
    `dequeue_at` timestamp(3) DEFAULT NULL COMMENT '离开队列时间',
    `max_wait_sec` int NOT NULL DEFAULT 600 COMMENT '最大排队时长（秒）',
    `ext_json` json DEFAULT NULL COMMENT '扩展信息',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_ticket` (`ent_id`, `ticket_id`),
    KEY `idx_queue_waiting` (`ent_id`, `skill_group_id`, `state`, `priority`, `enqueue_at`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '排队票据';

-- 7) 消息（强幂等：mid 唯一；会话内 seq 唯一）
CREATE TABLE `t_messages` (
   `id` bigint NOT NULL AUTO_INCREMENT COMMENT '内部主键',
   `ent_id` bigint NOT NULL DEFAULT 1 COMMENT '企业/租户ID',
   `mid` varchar(64) NOT NULL COMMENT '消息唯一ID（客户端UUID或服务端生成）',
   `conv_id` varchar(64) NOT NULL COMMENT '会话业务ID（逻辑外键：conversations.conv_id）',
   `sender_role` enum('user','agent','system') NOT NULL COMMENT '发送者角色',
   `sender_id` varchar(64) NOT NULL COMMENT '发送者业务ID（uid/agent_id/system）',
   `seq` bigint NOT NULL COMMENT '会话内序号（平台分配）',
   `type` enum('text','image','file','form','card') NOT NULL COMMENT '消息类型',
   `content_json` json NOT NULL COMMENT '消息内容（含文本、卡片JSON、附件ID等）',
   `ts_client` bigint DEFAULT NULL COMMENT '客户端发送毫秒时间戳',
   `ts_server` timestamp(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '服务端入库时间',
   `revoked` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否撤回',
   `ext_json` json DEFAULT NULL COMMENT '扩展信息',
   PRIMARY KEY (`id`),
   UNIQUE KEY `uk_mid` (`ent_id`, `mid`),
   UNIQUE KEY `uk_conv_seq` (`ent_id`, `conv_id`, `seq`),
   KEY `idx_conv_time` (`ent_id`, `conv_id`, `ts_server`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '消息主表';

-- 8) 消息回执（坐席端可见的已读/送达）
CREATE TABLE `t_message_receipts` (
   `id` bigint NOT NULL AUTO_INCREMENT COMMENT '内部主键',
   `ent_id` bigint NOT NULL DEFAULT 1 COMMENT '企业/租户ID',
   `mid` varchar(64) NOT NULL COMMENT '逻辑外键：messages.mid',
   `conv_id` varchar(64) NOT NULL COMMENT '会话业务ID',
   `delivered_at` timestamp(3) DEFAULT NULL COMMENT '平台成功投递到坐席的时间',
   `read_by` varchar(64) DEFAULT NULL COMMENT '阅读人（agent_id）',
   `read_at` timestamp(3) DEFAULT NULL COMMENT '阅读时间',
   PRIMARY KEY (`id`),
   UNIQUE KEY `uk_mid_unique` (`ent_id`, `mid`),
   KEY `idx_conv` (`ent_id`, `conv_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '消息回执';

-- 9) 转接记录
CREATE TABLE `t_transfers` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '内部主键',
    `ent_id` bigint NOT NULL DEFAULT 1 COMMENT '企业/租户ID',
    `transfer_no` varchar(64) NOT NULL COMMENT '转接单号（t_xxx）',
    `conv_id` varchar(64) NOT NULL COMMENT '会话业务ID',
    `from_agent_id` bigint NOT NULL COMMENT '转出坐席ID',
    `to_agent_id` bigint DEFAULT NULL COMMENT '指定转入坐席ID（为空时按规则择优）',
    `to_skill_group_id` bigint DEFAULT NULL COMMENT '转入技能组ID',
    `reason` varchar(256) DEFAULT NULL COMMENT '转接原因',
    `auto` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否自动转接',
    `state` enum('requested','success','failed') NOT NULL DEFAULT 'requested' COMMENT '转接状态',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `finished_at` timestamp(3) DEFAULT NULL COMMENT '完成时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_transfer` (`ent_id`, `transfer_no`),
    KEY `idx_conv_transfer` (`ent_id`, `conv_id`, `state`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '转接记录';

-- 10) 留言
CREATE TABLE `t_leave_messages` (
 `id` bigint NOT NULL AUTO_INCREMENT COMMENT '内部主键',
 `ent_id` bigint NOT NULL DEFAULT 1 COMMENT '企业/租户ID',
 `user_id` bigint NOT NULL COMMENT '用户ID（逻辑外键：users.id）',
 `skill_group_id` bigint NOT NULL COMMENT '技能组ID',
 `conv_id` varchar(64) DEFAULT NULL COMMENT '如复用会话ID则填；一般新建留言会话并关闭',
 `title` varchar(128) DEFAULT NULL COMMENT '留言主题',
 `content` text NOT NULL COMMENT '留言内容',
 `contact` varchar(128) DEFAULT NULL COMMENT '联系方式（回拨/邮箱等）',
 `state` enum('new','replied','closed') NOT NULL DEFAULT 'new' COMMENT '留言状态',
 `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
 `modify_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
 PRIMARY KEY (`id`),
 KEY `idx_leave` (`ent_id`, `skill_group_id`, `state`, `create_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '留言';

-- 11) 附件（OSS）
CREATE TABLE `t_attachments` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '内部主键',
  `ent_id` bigint NOT NULL DEFAULT 1 COMMENT '企业/租户ID',
  `file_id` varchar(64) NOT NULL COMMENT '文件ID（供消息引用）',
  `owner_type` enum('message','leave') NOT NULL COMMENT '所属类型',
  `owner_id` bigint NOT NULL COMMENT '消息ID或留言ID（内部主键）',
  `type` enum('image','file') NOT NULL COMMENT '附件类型',
  `url` varchar(512) NOT NULL COMMENT 'OSS 访问URL（建议STS签名临时URL）',
  `md5` char(32) DEFAULT NULL COMMENT '文件MD5',
  `size` bigint DEFAULT NULL COMMENT '文件大小',
  `expire_at` timestamp(3) DEFAULT NULL COMMENT '临时URL过期时间（如采用STS）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `modify_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_file` (`ent_id`, `file_id`),
  KEY `idx_owner` (`ent_id`, `owner_type`, `owner_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '附件';

-- 12) 坐席状态变更历史（审计/统计）
CREATE TABLE `t_agent_status_history` (
   `id` bigint NOT NULL AUTO_INCREMENT COMMENT '内部主键',
   `ent_id` bigint NOT NULL DEFAULT 1 COMMENT '企业/租户ID',
   `agent_id` varchar(64) NOT NULL COMMENT '坐席唯一ID',
   `from_status` enum('online','busy','offline') NOT NULL COMMENT '变更前状态',
   `to_status` enum('online','busy','offline') NOT NULL COMMENT '变更后状态',
   `reason` varchar(128) DEFAULT NULL COMMENT '状态变更原因',
   `ts` timestamp(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '变更时间',
   `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
   `modify_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
   PRIMARY KEY (`id`),
   KEY `idx_agent_status` (`ent_id`, `agent_id`, `ts`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '坐席状态历史';

