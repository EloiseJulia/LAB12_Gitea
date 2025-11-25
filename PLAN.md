# Architecture Plan - Gitea Deployment

**Student:** Zhuanz  
**Student ID:** 2023900907

## 1. Services Needed

**PostgreSQL Database:**
- Docker image: `postgres:15-alpine`
- Service name: `db`
- Why this image? 
  - PostgreSQL 15 是当前稳定版本，提供可靠的数据存储
  - Alpine 版本体积小、安全性高，适合生产环境
  - 官方维护的镜像，更新及时且文档完善

**Gitea Application:**
- Docker image: `gitea/gitea:latest`
- Service name: `gitea`
- Why this image?
  - Gitea 官方维护的 Docker 镜像，保证稳定性和安全性
  - 使用 latest 标签获取最新功能和修复
  - 支持通过环境变量灵活配置，无需修改代码

## 2. Environment Variables

**PostgreSQL requires:**
- `POSTGRES_USER`: 数据库用户名，用于创建数据库管理员账户
- `POSTGRES_PASSWORD`: 数据库密码，必须与 Gitea 配置中的密码匹配
- `POSTGRES_DB`: 数据库名称，Gitea 将使用此数据库存储元数据

**Gitea requires:**
- `USER_UID`: 运行 Gitea 的用户 ID（Mac 系统为 502）
- `USER_GID`: 运行 Gitea 的组 ID（Mac 系统为 20）
- `GITEA__database__DB_TYPE`: 数据库类型，设置为 `postgres`
- `GITEA__database__HOST`: 数据库主机地址，使用服务名 `db:5432`
- `GITEA__database__NAME`: 数据库名称，必须与 `POSTGRES_DB` 匹配
- `GITEA__database__USER`: 数据库用户名，必须与 `POSTGRES_USER` 匹配
- `GITEA__database__PASSWD`: 数据库密码，必须与 `POSTGRES_PASSWORD` 完全一致
- `GITEA__server__ROOT_URL`: Gitea Web UI 的根 URL，设置为 `http://localhost:3000/`
- `GITEA__server__SSH_PORT`: SSH 端口，设置为 `2222`（容器内部仍使用 22）

**How do you ensure passwords match?**
- 在 `.env` 文件中定义统一的变量，如 `DB_PASSWORD`
- PostgreSQL 使用 `${DB_PASSWORD}`，Gitea 使用相同的 `${DB_PASSWORD}`
- 这样确保两个服务使用完全相同的密码

**Critical question:** What happens if POSTGRES_PASSWORD ≠ GITEA_DB_PASSWORD?
- Gitea 将无法连接到 PostgreSQL 数据库
- 容器启动时会报错：`dial tcp: lookup db on 127.0.0.11:53: no such host` 或认证失败
- 服务无法正常工作，需要检查环境变量配置

## 3. Volumes

**PostgreSQL volume:**
- Volume name: `postgres-data`
- Container path: `/var/lib/postgresql/data`
- What is stored here?
  - 数据库的所有数据文件
  - 表、索引、事务日志
  - 用户权限和配置信息
  - 如果不使用卷，容器删除后所有数据将丢失

**Gitea volume:**
- Volume name: `gitea-data`
- Container path: `/data`
- What is stored here?
  - Git 仓库文件（所有用户的代码仓库）
  - Gitea 配置文件
  - 附件和上传的文件
  - 日志文件
  - 如果不使用卷，所有仓库和配置在容器重启后会丢失

**Question:** What happens to data if we don't use volumes?
- 数据存储在容器的可写层中
- 当容器被删除时，所有数据都会丢失
- 无法在容器重启之间保持数据持久化
- 无法备份和恢复数据
- 生产环境中这是不可接受的

## 4. Networking

**How Gitea reaches PostgreSQL:**
- Database hostname in Gitea config: `db`（Docker Compose 服务名）
- Why not use "localhost"?
  - 在容器内部，`localhost` 指向容器自身，而不是其他容器
  - PostgreSQL 运行在独立的容器中，需要使用服务名访问
- Why not use IP address?
  - Docker Compose 会动态分配 IP 地址，重启后可能变化
  - 使用服务名更稳定可靠，Docker 的 DNS 解析会自动处理
  - 配置更清晰，易于维护

**Network name:** `gitea-network`
- 使用自定义 bridge 网络
- 允许容器之间通过服务名通信
- 隔离于其他 Docker 网络，提高安全性

## 5. Startup Order

**Which service starts first?** PostgreSQL 数据库必须先启动
- Gitea 应用依赖于数据库来存储和读取数据
- 如果 Gitea 先启动，它会尝试连接数据库但失败
- 数据库需要时间初始化，特别是首次启动时

**How to ensure database is ready before Gitea starts?**
- 使用 `depends_on` 配置服务依赖关系
- 结合 `healthcheck` 机制，等待数据库健康检查通过
- PostgreSQL 健康检查使用 `pg_isready -U ${POSTGRES_USER} -d ${POSTGRES_DB}` 命令
- 配置 `condition: service_healthy` 确保数据库完全就绪后才启动 Gitea

**What happens if Gitea starts before PostgreSQL is ready?**
- Gitea 会尝试连接数据库但失败
- 容器可能进入重启循环，不断尝试连接
- 日志中会显示连接错误：`dial tcp: lookup db` 或 `authentication failed`
- 用户体验差，需要手动重启服务
- 可能导致数据不一致或配置错误

## 6. Port Mappings

**Gitea Web UI:**
- Container port: `3000`
- Host port: `3000`
- 用户通过浏览器访问 `http://localhost:3000` 使用 Web 界面

**Gitea SSH:**
- Container port: `22`（容器内部 SSH 端口）
- Host port: `2222`（映射到主机的端口）
- Why can't we use port 22 on host?
  - 端口 22 是系统 SSH 服务的标准端口
  - Mac 系统已经使用端口 22 用于远程登录
  - 如果映射到 22，会与系统 SSH 冲突，导致无法访问系统
  - 使用 2222 可以避免冲突，同时保持 Git SSH 操作的功能

**PostgreSQL:**
- Container port: `5432`（PostgreSQL 默认端口）
- Host port: 不暴露到主机
- Why not expose?
  - PostgreSQL 只需要被 Gitea 容器访问，不需要外部访问
  - 不暴露端口可以提高安全性，减少攻击面
  - 通过 Docker 内部网络，Gitea 可以安全地访问数据库
  - 如果需要调试，可以使用 `docker compose exec` 进入容器访问

---

**This plan shows you understand the architecture before writing code!**

