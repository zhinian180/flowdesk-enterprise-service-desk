# 02 · 技术架构与关键设计

## 1. 总体架构

```mermaid
flowchart LR
    U[浏览器 / Vue 3 + TypeScript] --> N[Nginx]
    N -->|/api| A[Spring Boot REST API]
    A --> S[Spring Security + JWT]
    A --> B[业务 Service]
    B --> M[MyBatis-Plus Mapper]
    M --> DB[(MySQL 8.4)]
    B --> R[(Redis Cache)]
    B --> E[事务提交后事件]
    E --> Q[(RabbitMQ)]
    Q --> C[通知消费者]
    C --> DB
```

## 2. 为什么先做模块化单体

项目当前是单一业务域、单个开发者、演示规模数据。模块化单体能降低部署、调试和本地资源成本，同时保留清晰的 Controller / Service / Mapper 分层。消息通知作为异步边界接入 RabbitMQ；未来若通知服务需要独立扩缩容，再将消费者拆为独立服务。没有真实负载指标之前，不把系统拆成多个微服务。

## 3. 数据模型

```mermaid
erDiagram
  fd_user ||--o{ fd_ticket : requests
  fd_user ||--o{ fd_ticket : assigned_to
  fd_ticket ||--o{ fd_ticket_comment : has
  fd_ticket ||--o{ fd_ticket_history : records
  fd_ticket ||--o{ fd_ticket_worklog : tracks
  fd_user ||--o{ fd_notification : receives
  fd_user ||--o{ fd_knowledge_article : authors
```

| 表 | 用途 | 关键索引 |
|---|---|---|
| fd_user | 用户与角色 | username UNIQUE |
| fd_ticket | 工单主表 | requester+created、assignee+status、status+priority、SLA due |
| fd_ticket_comment | 公开回复/内部备注 | ticket_id+created_at |
| fd_ticket_history | 状态和操作历史 | ticket_id+created_at |
| fd_ticket_worklog | 处理工时 | ticket_id |
| fd_knowledge_article | 知识文章 | title/content FULLTEXT |
| fd_notification | 站内通知 | user_id+read_flag+created_at |

## 4. JWT 认证与 RBAC

1. 登录接口调用 `AuthenticationManager`，由 `UserDetailsService` 从 MySQL 读取账号。
2. 密码使用 BCrypt 校验；成功后签发短期 JWT（当前 Demo 配置 12 小时）。
3. JWT Filter 读取 Authorization: Bearer，验签、验过期并构造 `LoginPrincipal`。
4. URL 默认必须登录；写操作通过 `@PreAuthorize` 或 Service 层角色规则限制。
5. 工单读取另外按 requesterId 做数据范围校验，RBAC 不等于数据权限。

面试时要特别区分：认证回答“你是谁”，授权回答“你能做什么”，数据权限回答“你能看哪些数据”。

## 5. MySQL 与事务

工单创建/指派/状态流转使用 `@Transactional`，主表变更与 `fd_ticket_history` 同事务提交。数据库索引覆盖常见过滤条件。当前列表组装用户名称采用演示规模下的简单查询；生产优化要将列表查询改为 JOIN/DTO 投影，避免 N+1，并用 EXPLAIN 验证索引。

## 6. Redis 缓存

知识库搜索缓存 5 分钟，缓存键区分关键字；新增文章后通过 `@CacheEvict(allEntries=true)` 清理知识库缓存。当前没有复杂写缓存场景，因此不引入高成本的双写一致性方案。需要理解缓存穿透、击穿、雪崩和失效策略，并说明该 Demo 的缓存范围有限。

## 7. RabbitMQ 异步通知

主业务 Service 在事务中发布 Spring 事件，`@TransactionalEventListener(AFTER_COMMIT)` 在事务提交后发送 RabbitMQ 消息。通知消费者收到 `ticket.*` 消息后写入站内通知表。当前未实现 Outbox/死信/告警/人工补偿，因此不要宣称“消息绝对可靠”；下一步应以 Outbox 表保证业务数据和待发送事件同事务落库，再增加幂等消费与重试。

## 8. SLA 计算

当前把每个优先级映射为首次响应和解决目标时长，并在工单创建时保存 deadline；看板按 deadline 与首次响应/解决时间比较计算是否超时。该模型简单、可解释，适合演示；真实 ITSM 需引入工作日历、节假日、暂停计时规则、定时预警和历史快照。

## 9. 安全与部署

- BCrypt 密码哈希；JWT 密钥通过环境变量注入。
- Nginx 反向代理 API，避免前端写死后端地址。
- Docker Compose 编排 MySQL、Redis、RabbitMQ、API 和前端。
- Caddy 作为可选生产 profile，自动申请 HTTPS 证书。
- Demo 账号只在 `DEMO_SEED=true` 时创建；公网部署必须关闭 Demo Seed 并使用唯一管理员密码。
