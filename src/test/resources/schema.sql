-- H2 测试数据库初始化脚本

-- 人工会话表
CREATE TABLE IF NOT EXISTS manual_session (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(64) NOT NULL UNIQUE,
    user_id VARCHAR(64) NOT NULL,
    agent_id BIGINT,
    skill_group_id BIGINT,
    queue_id BIGINT,
    status INT NOT NULL DEFAULT 0,
    priority INT DEFAULT 0,
    queue_position INT,
    started_at TIMESTAMP,
    accepted_at TIMESTAMP,
    ended_at TIMESTAMP,
    last_message_time TIMESTAMP,
    remark VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modify_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_agent_id (agent_id),
    INDEX idx_status (status)
);

-- 坐席表
CREATE TABLE IF NOT EXISTS agent (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    agent_code VARCHAR(32) NOT NULL UNIQUE,
    user_id VARCHAR(64),
    agent_name VARCHAR(64) NOT NULL,
    status INT NOT NULL DEFAULT 0,
    max_concurrent_sessions INT DEFAULT 5,
    current_sessions INT DEFAULT 0,
    last_online_time TIMESTAMP,
    last_offline_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modify_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_user_id (user_id)
);

-- 技能组表
CREATE TABLE IF NOT EXISTS skill_group (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    group_code VARCHAR(32) NOT NULL UNIQUE,
    group_name VARCHAR(64) NOT NULL,
    description VARCHAR(255),
    priority INT DEFAULT 0,
    status INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modify_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 坐席技能组关联表
CREATE TABLE IF NOT EXISTS agent_skill_group (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    agent_id BIGINT NOT NULL,
    skill_group_id BIGINT NOT NULL,
    skill_level INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_agent_skill (agent_id, skill_group_id),
    INDEX idx_agent_id (agent_id),
    INDEX idx_skill_group_id (skill_group_id)
);

-- 会话队列表
CREATE TABLE IF NOT EXISTS session_queue (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(64) NOT NULL,
    skill_group_id BIGINT NOT NULL,
    priority INT DEFAULT 0,
    status INT DEFAULT 0,
    enqueue_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    dequeue_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modify_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_session_id (session_id),
    INDEX idx_skill_group_status (skill_group_id, status)
);

-- 人工消息表
CREATE TABLE IF NOT EXISTS manual_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    message_id VARCHAR(64) NOT NULL UNIQUE,
    session_id VARCHAR(64) NOT NULL,
    sender_id VARCHAR(64) NOT NULL,
    sender_type INT NOT NULL,
    receiver_id VARCHAR(64),
    content TEXT,
    message_type INT DEFAULT 1,
    status INT DEFAULT 0,
    send_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_session_id (session_id),
    INDEX idx_sender_id (sender_id)
);

-- 离线消息表
CREATE TABLE IF NOT EXISTS message_offline (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    message_id VARCHAR(64) NOT NULL,
    receiver_id VARCHAR(64) NOT NULL,
    content TEXT,
    status INT DEFAULT 0,
    retry_count INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modify_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_receiver_status (receiver_id, status)
);

-- 留言表
CREATE TABLE IF NOT EXISTS leave_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL,
    skill_group_id BIGINT,
    content TEXT,
    contact_info VARCHAR(128),
    status INT DEFAULT 0,
    reply_content TEXT,
    reply_agent_id BIGINT,
    reply_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modify_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
);

-- 会话转接表
CREATE TABLE IF NOT EXISTS session_transfer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(64) NOT NULL,
    from_agent_id BIGINT NOT NULL,
    to_agent_id BIGINT,
    to_skill_group_id BIGINT,
    transfer_type INT NOT NULL,
    reason VARCHAR(255),
    status INT DEFAULT 0,
    transfer_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    accept_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_session_id (session_id),
    INDEX idx_from_agent (from_agent_id)
);

-- 坐席状态日志表
CREATE TABLE IF NOT EXISTS agent_status_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    agent_id BIGINT NOT NULL,
    old_status INT,
    new_status INT NOT NULL,
    reason VARCHAR(255),
    operator VARCHAR(64),
    change_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_agent_id (agent_id),
    INDEX idx_change_time (change_time)
);

-- 坐席工作统计表
CREATE TABLE IF NOT EXISTS agent_work_stats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    agent_id BIGINT NOT NULL,
    stat_date DATE NOT NULL,
    total_sessions INT DEFAULT 0,
    total_messages INT DEFAULT 0,
    online_duration BIGINT DEFAULT 0,
    busy_duration BIGINT DEFAULT 0,
    idle_duration BIGINT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modify_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_agent_date (agent_id, stat_date),
    INDEX idx_stat_date (stat_date)
);

-- 会话评价表
CREATE TABLE IF NOT EXISTS session_evaluation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(64) NOT NULL UNIQUE,
    agent_id BIGINT NOT NULL,
    user_id VARCHAR(64) NOT NULL,
    score INT,
    comment TEXT,
    tags VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_agent_id (agent_id),
    INDEX idx_session_id (session_id)
);

-- 队列配置表
CREATE TABLE IF NOT EXISTS queue_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    skill_group_id BIGINT NOT NULL UNIQUE,
    strategy VARCHAR(32) DEFAULT 'ROUND_ROBIN',
    max_queue_size INT DEFAULT 100,
    max_wait_time INT DEFAULT 1800,
    priority_enabled BOOLEAN DEFAULT FALSE,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modify_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
