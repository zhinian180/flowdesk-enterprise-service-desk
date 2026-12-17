# 03 · API 约定与测试场景

## 1. 统一响应

成功响应：

```json
{"success":true,"message":"操作成功","data":{}}
```

失败响应：

```json
{"success":false,"message":"不允许的工单状态流转：NEW -> CLOSED","data":null}
```

分页结构：`records / total / page / size / pages`。认证失败返回 401，权限不足返回 403，工单状态冲突返回 409，参数校验失败返回 400。

## 2. 登录与鉴权

```http
POST /api/auth/login
Content-Type: application/json

{"username":"admin","password":"FlowDesk@2026"}
```

后续请求带上：`Authorization: Bearer <token>`。

## 3. 工单常用调用

```http
POST /api/tickets
Authorization: Bearer <token>
Content-Type: application/json

{"subject":"VPN 无法访问内网","description":"连接成功但无法访问 Git 服务","category":"网络与 VPN","priority":"HIGH"}
```

```http
PATCH /api/tickets/123/assignee
Content-Type: application/json

{"assigneeId":456}
```

```http
PATCH /api/tickets/123/status
Content-Type: application/json

{"status":"IN_PROGRESS","note":"开始排查 DNS 解析"}
```

```http
POST /api/tickets/123/comments
Content-Type: application/json

{"content":"请提供 VPN 客户端日志","internalNote":false}
```

## 4. 手工验收矩阵

| 编号 | 角色 | 前置条件 | 操作 | 预期结果 |
|---|---|---|---|---|
| AUTH-01 | 任意 | 有效账号 | 正确账号密码登录 | 返回 JWT 和角色 |
| AUTH-02 | 任意 | 有效账号 | 错误密码 | 401，不返回 token |
| ACL-01 | 客户 A | 存在客户 B 工单 | GET 客户 B 的工单 ID | 返回 404，不泄漏存在性 |
| ACL-02 | 客户 | 已登录 | 创建内部备注 | 返回 403 |
| TKT-01 | 客户 | 已登录 | 创建 HIGH 工单 | 自动生成编号及 60min/8h SLA |
| TKT-02 | 客服 | 工单 NEW | 指派客服 | 状态 ASSIGNED、历史新增 |
| TKT-03 | 客服 | 工单 NEW | 直接跳转 CLOSED | 返回 409 |
| TKT-04 | 客服 | 工单 IN_PROGRESS | 添加内部备注 | 客服可见，客户详情不返回该备注 |
| TKT-05 | 客服 | 工单处理中 | 登记 35 分钟工时 | 工时列表和历史增加记录 |
| TKT-06 | 客户 | 本人工单已 RESOLVED | 确认关闭 | 状态 CLOSED |
| SLA-01 | 客服 | 优先级 URGENT | 创建工单 | 首响 deadline=创建时间+15min，解决 deadline=+4h |
| MQ-01 | 客户/客服 | RabbitMQ 正常 | 创建/指派/变更状态 | 目标用户收到站内通知 |
| CACHE-01 | 任意 | Redis 正常 | 连续搜索知识文章 | 第二次读取可命中缓存 |
| CACHE-02 | 客服 | 已缓存知识列表 | 发布新文章 | 缓存失效后可搜索新文章 |

## 5. 自动化测试

当前包含 `TicketWorkflowPolicyTest` 与 `SlaPolicyTest`，验证状态机边界和 SLA 时长映射。执行：

```bash
cd backend && mvn test
```

前端类型检查与打包：

```bash
cd frontend && npm install && npm run build
```

后续建议增加：Spring Boot Web 层权限集成测试、MySQL/Redis/RabbitMQ Testcontainers 测试、状态机端到端测试、消息重复投递幂等测试和 SLA 时区测试。
