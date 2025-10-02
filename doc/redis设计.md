| Key                             | 类型         | 生产者                | 消费者         | 说明与变化规则                                                                                  |
| ------------------------------- | ---------- | ------------------ | ----------- | ---------------------------------------------------------------------------------------- |
| `queue:{ent}:{sg}:fifo`         | LIST       | 接入层/路由服务           | 分配器Actor    | 入队：`LPUSH`；出队：`RPOP`；**只记录 ticket 的业务串**（建议 JSON：`{ticketId, uid, priority, convHint?}`） |
| `queue:{ent}:{sg}:prio`         | ZSET       | 接入层/路由服务           | 分配器Actor    | 优先级队列：`ZADD score=ticketPriority`；出队：`ZPOPMIN`（原子弹出）                                     |
| `queue:pos:{ticketId}`          | STRING/INT | 分配器Actor（周期刷新）     | H5 用户端      | 排队位次镜像（可选）。用户端读，不参与路由                                                                    |
| `agents:sg:{sg}:idle`           | ZSET       | Online 服务/分配器Actor | 分配器Actor    | **可接单坐席集合**。`score`=“当前负载”或“权重函数”，分配器取 **ZRANGE 0 0**                                    |
| `agent:{agentId}:load`          | INT        | 分配器Actor           | 分配器Actor/监控 | 当前承载会话数；进入会话：`INCR`，结束/转接出：`DECR`                                                        |
| `online:agent:{agentId}`        | HASH/JSON  | Presence 服务        | 分配器Actor    | `{status, maxLoad, skillGroupId, weight...}`，供分配器读取状态和上限                                 |
| `conv:{convId}:seq`             | INT        | 消息服务               | 消息服务        | 会话发消息取号：`INCR`；与分配关系弱                                                                    |
| `msg:dedup:{mid}`               | STRING     | 消息服务               | 消息服务        | 幂等去重，TTL 7d                                                                              |
| `offline_cursor:{uid}:{convId}` | INT        | 消息服务               | 消息服务        | 离线补拉游标                                                                                   |


二、Redis Key 设计（带注释）
===================

> **命名约定**：`{}` 花括号段用于 Redis Cluster hash tag，确保同一会话路由到同一槽位，减少跨槽操作。

```
# 在线 & 状态镜像
online:user:{uid}                 -> HASH/JSON   // {status: online/offline, convIds:[], lastSeen:ms}
online:agent:{agentId}            -> HASH/JSON   // {status, load, maxLoad, skillGroupId, ...}

# 坐席容量/集合（路由分配使用）
agent:{agentId}:load              -> INT         // 当前并发会话数
agents:sg:{sg}:idle               -> ZSET        // 可接单坐席集合，score可设为 当前负载 或 负载权重

# 会话内序号（强顺序）
conv:{convId}:seq                 -> INT         // INCR 生成消息seq（单调递增）

# 排队结构（按策略选择其一或并存）
queue:{ent}:{sg}:fifo             -> LIST        // FIFO 队列（LPUSH/BRPOP）
queue:{ent}:{sg}:prio             -> ZSET        // 优先级队列（score 越小优先）
queue:{ent}:{sg}:vip              -> ZSET        // VIP 队列（可与 prio 合并，score=prio-Δ）

# 幂等去重
msg:dedup:{mid}                   -> STRING(1)   // SETNX 成功即首次处理；TTL=7d

# 已读位图/游标
read:{convId}                     -> BITMAP      // 以 seq 为位偏移；只坐席可见
offline_cursor:{uid}:{convId}     -> INT         // 用户端最后确认的 seq（用于增量补拉）

# 排队位次镜像（可选，用于用户端回显）
queue:pos:{ticketId}              -> INT         // 当前位次；由后台异步刷新

# 速率限制
rl:user:{uid}                     -> TOKEN_BUCKET/LEAKY  // 防刷
rl:agent:{agentId}                -> TOKEN_BUCKET/LEAKY
```

一、Redis 数据结构（业务含义 + 使用场景 + 示例）
1) 排队队列（FIFO / 优先级二选一）

FIFO 队列

Key：queue:1001:pre_sales:fifo（LIST）

谁写：接入/路由服务在“用户点击咨询”时 LPUSH；

谁读：分配器 Actor 使用 RPOP（弹出最早进入的票据）；

内容：票据 JSON（推荐），含 ticketId/uid/priority/...。

示例值：

RPOP queue:1001:pre_sales:fifo
→ {"ticketId":"q_20250927_00001","uid":"U-9001","priority":10}


优先级队列（替代 FIFO）

Key：queue:1001:pre_sales:prio（ZSET）

谁写：路由服务 ZADD score=priority member=ticketJson（score 越小越优先；VIP 可负分）

谁读：分配器 ZPOPMIN 原子弹出

示例值：

ZRANGE queue:1001:pre_sales:prio 0 1 WITHSCORES
→ {"ticketId":"q_20250927_00002","uid":"U-9002","priority":-100}  -100


本次主流程用 FIFO 演示；若你用优先级，只需把 RPOP 换成 ZPOPMIN。

2) 可接单坐席集合（Idle Pool）

Key：agents:sg:pre_sales:idle（ZSET）

谁写：Presence（上下线/置忙时）与分配器（接/释单时）；

谁读：分配器；

score 含义：建议 score = 当前负载 load（越小越靠前）。

示例值：

ZRANGE agents:sg:pre_sales:idle 0 -1 WITHSCORES
→ "agentId-002" 0
"agentId-001" 0

3) 坐席负载计数

Key：agent:agentId-001:load（STRING/INT）

谁写：分配器（分配成功 +1；结束/转接出 -1）

谁读：分配器、监控

示例值：

GET agent:agentId-001:load → 0

4) 坐席在线镜像

Key：online:agent:agentId-001（HASH/JSON）

谁写：Presence（登录/心跳/LWT）

谁读：分配器

字段：status=online|busy|offline、maxLoad、skillGroupId

示例值：

HGETALL online:agent:agentId-001
→ {status:"online", maxLoad:"5", skillGroupId:"pre_sales"}

5) 会话内消息序号（单会话有序）

Key：conv:c_20250927_00001:seq（STRING/INT）

谁写/读：消息服务（每条消息 INCR），客户端按 seq 渲染

示例：第一次 INCR 得 1，第二次得 2 …

6) 幂等去重（消息 mid）

Key：msg:dedup:<mid>（STRING）

谁写/读：消息服务（SETNX 成功才处理，EX=7d）

示例：

SETNX msg:dedup:mid-u-hello-1 1 EX 604800 → 1（首次）


注意：因为排队期禁止发言，本流程直到“分配成功”才会出现消息相关键的写入。