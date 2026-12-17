# 04 · 部署与公网验收

## 1. 部署目标

本项目采用 Docker Compose，适合个人作品集使用一台 Linux 云服务器部署。建议先本地运行通过验收，再部署公网。建议服务器规格至少 2 vCPU / 4 GB RAM，磁盘 40 GB 起（这是个人演示环境建议，不代表压测后的容量结论）。

## 2. 服务器准备

准备一台 Ubuntu 22.04/24.04 或兼容的 Linux 主机，安装 Docker Engine 和 Docker Compose v2。配置防火墙，仅公开 SSH（限制来源 IP）、80 和 443；MySQL 3306、Redis 6379、RabbitMQ 5672/15672 不应直接暴露公网。

## 3. 获取代码与配置

```bash
git clone <你的 GitHub 仓库地址>
cd flowdesk
cp .env.example .env
nano .env
```

公网环境至少修改：

```dotenv
DB_USERNAME=flowdesk
DB_PASSWORD=<随机强密码>
MYSQL_ROOT_PASSWORD=<另一组随机强密码>
REDIS_PASSWORD=<另一组随机强密码>
RABBITMQ_USERNAME=flowdesk
RABBITMQ_PASSWORD=<另一组随机强密码>
JWT_SECRET=<至少32字节随机密钥>
DEMO_SEED=false
BOOTSTRAP_ADMIN_USERNAME=<唯一管理员用户名>
BOOTSTRAP_ADMIN_PASSWORD=<至少12位随机强密码>
BOOTSTRAP_ADMIN_DISPLAY_NAME=系统管理员
DOMAIN=<你自己的域名>
```

将域名 A/AAAA 记录指向服务器公网 IP。不要把 `.env` 提交进 Git，也不要把 `.env` 放在网站根目录。

## 4. 启动 HTTPS 版本

```bash
docker compose --profile production up -d --build
docker compose ps
docker compose logs -f --tail=200 api
```

Caddy 会为 `DOMAIN` 配置自动 HTTPS；域名 DNS 尚未生效或公网 80/443 不通时，证书申请会失败。可先使用普通模式验证：

```bash
docker compose up -d --build
```

普通模式通过 `http://服务器IP:8088` 访问，不适合长期公开使用。

## 5. 运行后检查

```bash
curl -fsS https://<你的域名>/actuator/health
docker compose ps
docker compose logs --tail=200 api
```

随后用浏览器登录管理员账号，创建客服和客户账号，完成 `docs/03-api-and-test-cases.md` 中的核心验收场景。

## 6. 更新版本

```bash
git pull
docker compose --profile production up -d --build
```

升级前备份数据库：

```bash
docker compose exec -T mysql sh -c 'mysqldump -uroot -p"$MYSQL_ROOT_PASSWORD" flowdesk' > flowdesk-backup-$(date +%F-%H%M).sql
```

恢复时要先确认目标库和备份文件，不要直接对生产库执行未经验证的导入。

## 7. 上线前安全清单

- [ ] `DEMO_SEED=false`，没有默认 admin/agent/customer 账号。
- [ ] JWT、数据库、Redis、RabbitMQ 使用互不相同的随机密钥。
- [ ] `.env` 权限设为仅部署用户可读，文件未推送 Git。
- [ ] 中间件端口没有映射到公网。
- [ ] Caddy HTTPS 证书有效，HTTP 自动跳转 HTTPS。
- [ ] 服务器启用系统更新和防火墙，SSH 禁止弱密码登录。
- [ ] 数据库设置定期备份和恢复演练。
- [ ] 检查日志不输出密码、JWT 或个人数据。
- [ ] 实际完成外网访问、三类角色权限和工单闭环验证。

> 只有在这份清单中关键项完成后，才可以将“公网部署并可访问”写进简历。部署成功不等于具备生产级高可用能力。


## 8. Railway 部署（GitHub Source）

推荐将应用拆成前端与后端两个 Dockerfile 服务，并单独配置三个中间件服务：

| Railway 服务 | Source Root Directory | 端口 / 私网 | 说明 |
|---|---|---|---|
| `api` | `/backend` | 8080，私网 endpoint 建议 `api` | Java Spring Boot API |
| `web` | `/frontend` | 80，绑定公网域名 | Nginx 静态站点并代理 `/api` |
| MySQL | Railway MySQL 模板 | 私网 | 数据持久化 |
| Redis | Railway Redis 模板 | 私网 | 知识库缓存 |
| RabbitMQ | `rabbitmq:4-management-alpine` | 5672 私网 | 异步通知队列；管理端口不公开 |

`web` 服务设置 `API_UPSTREAM=api.railway.internal:8080`。Docker Compose 本地运行时将同一变量设为 `api:8080`。这两种地址不能混用。

`api` 服务必须配置以下应用变量（密码和 JWT 密钥使用独立随机值）：

- `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`
- `REDIS_HOST`、`REDIS_PORT`、`REDIS_PASSWORD`
- `RABBITMQ_HOST`、`RABBITMQ_PORT`、`RABBITMQ_USERNAME`、`RABBITMQ_PASSWORD`
- `JWT_SECRET`（至少 32 字节随机值）
- `DEMO_SEED=false`
- `BOOTSTRAP_ADMIN_USERNAME`、`BOOTSTRAP_ADMIN_PASSWORD`

用 Railway 数据库服务提供的私网地址和端口填入上述连接变量。不要把 MySQL、Redis、RabbitMQ 的公网端口暴露出来。只有 `web` 服务绑定公网域名。服务启动成功后，分别检查 `https://<web-domain>/` 和 `https://<web-domain>/actuator/health`，并完成角色权限与工单闭环验收。

Railway 数据库、容器和公网流量可能产生费用；部署前应在 Railway 控制台核对当前计划和资源价格。不要因项目创建成功就将其表述为生产级高可用系统。
