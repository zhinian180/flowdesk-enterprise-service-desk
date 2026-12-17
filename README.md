# FlowDesk 企业服务工单管理平台

> Java 后端 / Vue 3 全栈作品集项目。业务主题为企业 IT 服务台：请求受理、工单分派、状态流转、SLA、内部协作、工时记录、知识沉淀和运营看板。

## 1. 项目定位

FlowDesk 采用**模块化单体**架构，先把边界清晰的业务闭环做好，而不是为了简历堆砌“微服务、高并发、分布式”。系统设计覆盖企业服务台常见角色和处理链路：

- 客户（REQUESTER）：提交工单、查看本人请求、补充信息、确认解决并关闭。
- 客服/工程师（AGENT）：查看待处理工单、指派、推进状态、添加公开回复/内部备注、登记工时。
- 管理员（ADMIN）：拥有客服权限、创建用户、维护知识文章、查看全局运营数据。

## 2. 技术栈

| 层次 | 技术 | 在项目中的用途 |
|---|---|---|
| 后端 | Java 21、Spring Boot 3.5.16 | REST API、依赖注入、事务、统一异常处理 |
| ORM | MyBatis-Plus 3.5.12 | Mapper、条件构造、分页查询 |
| 数据库 | MySQL 8.4 | 用户、工单、评论、历史、工时、知识库、通知 |
| 缓存 | Redis 7.4 | 知识库查询缓存（5 分钟 TTL） |
| 消息 | RabbitMQ 4 | 事务提交后发布工单事件，异步生成站内通知 |
| 安全 | Spring Security、BCrypt、JWT | 无状态认证、角色权限控制 |
| API | Springdoc OpenAPI | Swagger UI 接口调试 |
| 前端 | Vue 3、TypeScript、Vite、Pinia、Vue Router | 页面、状态管理、路由和类型约束 |
| UI/图表 | Element Plus、ECharts | 管理工作台、数据看板 |
| 部署 | Docker、Docker Compose、Nginx、Caddy、Railway | 容器化部署、前后端反向代理、HTTPS |

## 3. 功能清单

### 已编写的核心业务代码

- JWT 登录、用户身份解析、ADMIN/AGENT/REQUESTER 角色权限（Spring Security + 方法级权限注解）。
- 工单创建、分页/状态/优先级/关键词筛选、详情查看。
- 工单指派、状态机流转、客户/客服可见范围隔离。
- 客户公开回复、客服内部备注、处理工时登记。
- 首次响应 SLA（以客服首次公开回复记时）与解决 SLA 计算、超时状态展示。
- 工单历史轨迹、知识文章查询/发布、站内通知读写。
- Redis 知识库缓存、RabbitMQ 事务后事件通知。
- 数据看板：状态/优先级分布、近 7 天新增趋势和 SLA 超时数。
- 演示数据初始化、OpenAPI 文档、Docker Compose 编排。

### 目前明确不声称已经实现的能力

- 尚未实现多租户隔离、节假日/工作时间 SLA 日历、附件对象存储、邮件/短信真实网关、支付、分布式微服务治理。
- 当前 SLA 是自然时间口径；如果企业要求 9x5 工作时间，需要新增工作日历和定时计算。
- 当前 RabbitMQ 通知没有实现完整的 Outbox、死信队列与人工补偿面板；正式生产环境应补齐。
- 当前工单列表按页读取后在 Java 层组装展示名；数据规模扩大后应改为 JOIN / DTO 投影并补充慢 SQL 监控。

> 重要：源代码与部署配置已生成，但本工作环境没有 Maven、Docker，也无法访问 Maven Central/npm registry，因此未能在这里完成构建、容器启动或公网验收。请按下方步骤运行并通过验收，再把“已上线”写进简历。任何运行结果、性能指标、用户规模都不要编造。

## 4. 本地运行

### 环境要求

- JDK 21
- Maven 3.9+
- Node.js 22 + npm
- Docker Engine + Docker Compose v2

### 一键启动（推荐）

```bash
cp .env.example .env
# 本地演示：设置 DEMO_SEED=true
# 公网/正式演示：设置 DEMO_SEED=false，并配置唯一的 bootstrap 管理员账号、强密码和随机 JWT_SECRET

docker compose up -d --build
```

浏览器打开 `http://localhost:8088`。首次启动等待 MySQL/Redis/RabbitMQ 健康检查通过，以及 API 完成数据库初始化。

### 本地开发模式

先启动中间件：

```bash
docker compose up -d mysql redis rabbitmq
```

后端：

```bash
cd backend
mvn spring-boot:run
```

前端（新终端）：

```bash
cd frontend
npm install
npm run dev
```

前端开发服务器为 `http://localhost:5173`，Vite 将 `/api` 代理至 `localhost:8080`。

## 5. Railway 部署结构（GitHub 仓库部署）

建议拆成 5 个 Railway 服务：`api`（Root Directory `/backend`，Dockerfile Builder）、`web`（Root Directory `/frontend`，Dockerfile Builder）、MySQL、Redis、RabbitMQ。给 API 服务设置私网 endpoint `api`，web 服务设置 `API_UPSTREAM=api.railway.internal:8080`。API 服务需要配置 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`REDIS_HOST`、`REDIS_PORT`、`REDIS_PASSWORD`、`RABBITMQ_HOST`、`RABBITMQ_PORT`、`RABBITMQ_USERNAME`、`RABBITMQ_PASSWORD`、随机 `JWT_SECRET`、`DEMO_SEED=false`、`BOOTSTRAP_ADMIN_USERNAME` 和 `BOOTSTRAP_ADMIN_PASSWORD`。不要把生产密钥提交到 GitHub。

Railway 的 MySQL/Redis/RabbitMQ 私网地址及端口应使用各服务面板生成的变量；变量名以 Railway 实际提供的服务变量为准，不要照抄示例值。公网域名只绑定在 `web` 服务，API 和数据库服务不要开放公网入口。更详细的部署操作见 [`docs/04-deployment.md`](docs/04-deployment.md)。

## 6. 演示账号

只有 `DEMO_SEED=true` 时才会创建以下演示用户，三个账号初始密码均为 `FlowDesk@2026`：

| 角色 | 用户名 | 可演示的权限 |
|---|---|---|
| 管理员 | `admin` | 全部模块、用户创建、知识库发布 |
| 客服/工程师 | `agent` | 全部工单处理能力、内部备注、工时登记 |
| 客户 | `customer` | 创建工单、查看本人工单、公开回复、确认关闭 |

**不要把 DEMO_SEED=true 的默认账号直接暴露在公网。** 对公网部署请设置 `DEMO_SEED=false`，首次启动时配置 `BOOTSTRAP_ADMIN_USERNAME`、至少 12 位的 `BOOTSTRAP_ADMIN_PASSWORD` 和随机 `JWT_SECRET`。初始化后妥善保管 `.env`，不要提交到 Git。

## 7. 核心业务流程

1. 客户提交问题，系统生成工单编号并按优先级计算响应/解决时限。
2. 管理员/客服指派处理人，状态从 NEW 进入 ASSIGNED。
3. 工程师开始处理，状态进入 IN_PROGRESS；可公开回复客户或写内部备注，并登记工时。
4. 需要客户补充信息时转为 PENDING_CUSTOMER；收到回复后重新进入 IN_PROGRESS。
5. 修复完成后转为 RESOLVED；客户确认后转为 CLOSED。客服也可在授权范围内推进或重新打开工单。
6. 关键动作写入工单历史；事务提交后通过 RabbitMQ 发送事件，再异步生成站内通知。

更详细的规则见 [`docs/01-business-spec.md`](docs/01-business-spec.md)。

## 8. API 与调试

启动后：
- Docker Compose 部署：Swagger UI `http://localhost:8088/swagger-ui.html`，OpenAPI JSON `http://localhost:8088/v3/api-docs`，Health `http://localhost:8088/actuator/health`。
- 本地开发模式：将上述地址中的端口改为 `8080`。

常用 API：

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/auth/login` | 登录并获取 JWT |
| GET | `/api/auth/me` | 当前用户信息 |
| GET/POST | `/api/tickets` | 工单列表 / 创建 |
| GET | `/api/tickets/{id}` | 工单详情、评论、历史、工时 |
| PATCH | `/api/tickets/{id}/assignee` | 指派处理人 |
| PATCH | `/api/tickets/{id}/status` | 状态流转 |
| POST | `/api/tickets/{id}/comments` | 回复/内部备注 |
| POST | `/api/tickets/{id}/worklogs` | 登记工时 |
| GET | `/api/dashboard/summary` | 运营看板摘要 |
| GET/POST | `/api/knowledge` | 搜索 / 发布知识文章 |
| GET/POST | `/api/users` | 用户列表 / 管理员创建用户 |
| GET/PATCH/POST | `/api/notifications` | 通知列表、单条已读、全部已读 |

## 9. 项目验收清单

至少完成以下检查，才能在简历中将项目状态从“开发中”更新为“已完成/可演示”：

- [ ] Docker Compose 所有容器健康，页面能打开。
- [ ] 三种角色均可登录，客户无法读取他人工单，客户不能创建内部备注。
- [ ] 客户创建工单，工单编号、SLA 时间正确生成。
- [ ] 管理员指派给客服，客服开始处理、添加回复、内部备注和工时。
- [ ] 工单状态机拒绝不合法流转；客服解决后客户确认关闭。
- [ ] RabbitMQ 收到事件后生成对应用户的通知；通知已读状态正确。
- [ ] Redis 缓存能命中；修改知识文章后缓存失效。
- [ ] 看板统计与数据库记录一致；超时工单标识正确。
- [ ] Swagger 可调试，异常参数返回明确错误，`mvn test`、`npm run build` 通过。
- [ ] 公网部署使用独立密码、关闭 DEMO_SEED、配置 HTTPS；从外网完成一次演示流程。

## 10. 目录结构

```text
flowdesk/
├── backend/
│   ├── src/main/java/com/flowdesk/
│   │   ├── config/       # Security、MyBatis、Redis、RabbitMQ、演示数据
│   │   ├── controller/  # REST API
│   │   ├── dto/         # 请求/响应对象
│   │   ├── entity/      # 数据模型
│   │   ├── mapper/      # MyBatis-Plus Mapper
│   │   ├── messaging/   # 事务后事件与异步消费者
│   │   ├── security/    # JWT 与用户身份
│   │   └── service/     # 业务流程、SLA、状态机
│   └── src/test/        # SLA 与状态机单元测试
├── frontend/
│   ├── src/api/         # HTTP 封装与类型
│   ├── src/components/  # 主布局
│   ├── src/stores/      # Pinia 登录状态
│   └── src/views/       # 看板、工单、知识库、用户管理
├── deploy/              # Caddy HTTPS 配置
├── docs/                # 业务、架构、API、部署与面试说明
└── docker-compose.yml
```

## 11. 后续迭代建议

按业务价值排序，而不是技术名词排序：
1. 补充密码修改/重置、账号停用和登录失败限流。
2. 增加工作日历 SLA、定时预警任务和 SLA 报表。
3. 增加附件存储（MinIO/S3）、文件类型和大小校验。
4. 增加 Outbox + 重试 + 死信队列，保证通知可靠性。
5. 使用 Testcontainers 做 MySQL/Redis/RabbitMQ 集成测试，接入 CI。
6. 有明确业务负载和团队协作需求后，再讨论服务拆分。
