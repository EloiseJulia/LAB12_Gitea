# Gitea 部署项目

**学生姓名:** Zhuanz  
**学号:** 2023900907  
**日期:** 2025-11-25

## 项目描述

本项目使用 Docker Compose 部署了一个完整的 Gitea Git 服务器，包括：

- **Gitea**: 自托管的 Git 服务（类似 GitHub/Gitee）
- **PostgreSQL**: 用于存储 Gitea 的元数据
- **Web UI**: 通过 `http://localhost:3000` 访问
- **SSH Git 操作**: 通过端口 2222 进行 Git push/pull 操作

这是一个生产就绪的部署方案，支持数据持久化、健康检查和自动重启。

## 架构说明

### 服务组件

```
┌────────────────────────────────────────┐
│       Mac 主机                          │
│                                        │
│  Browser → :3000 → Gitea Web UI       │
│  Git CLI → :2222 → Git Push/Pull      │
└─────────────┬──────────────────────────┘
              │
     ┌────────┴────────┐
     ▼                 ▼
┌──────────┐      ┌──────────┐
│  Gitea   │─────→│PostgreSQL│
│          │      │          │
└──────────┘      └──────────┘
     │                  │
     ▼                  ▼
gitea-data      postgres-data
(repos)         (metadata)
```

### 端口映射

| 服务 | 容器端口 | 主机端口 | 说明 |
|------|---------|---------|------|
| Gitea Web | 3000 | 3000 | Web 界面访问 |
| Gitea SSH | 22 | 2222 | Git SSH 操作 |
| PostgreSQL | 5432 | (不暴露) | 仅内部访问 |

### 数据持久化

- **postgres-data**: 存储 PostgreSQL 数据库文件
- **gitea-data**: 存储 Git 仓库、配置和附件

### 网络配置

- 使用自定义 bridge 网络 `gitea-network`
- Gitea 通过服务名 `db` 访问 PostgreSQL
- 容器间通过 Docker DNS 自动解析

## 部署说明

### 前置要求

- Docker Desktop for Mac（已安装并运行）
- Docker Compose（已包含在 Docker Desktop 中）
- Git（用于克隆仓库和测试）

### 步骤 1: 克隆和设置

```bash
# 克隆仓库（如果还没有）
git clone <repository-url>
cd lab12_-gitea

# 切换到你的分支
git checkout 2023900907

# 验证文件存在
ls -la
# 应该看到: docker-compose.yml, .env.example, .gitignore, README.md, PLAN.md
```

### 步骤 2: 配置环境变量

```bash
# 从模板创建 .env 文件
cp .env.example .env

# 编辑 .env 文件，修改密码
nano .env
# 或者使用你喜欢的编辑器

# 生成强密码（可选）
openssl rand -base64 32 | tr -d '/+=' | cut -c1-32
```

**重要提示:**
- 必须修改 `POSTGRES_PASSWORD` 和 `GITEA_DB_PASSWORD` 为相同的强密码
- 确保两个密码完全一致，否则 Gitea 无法连接数据库
- `.env` 文件已在 `.gitignore` 中，不会被提交到 Git

### 步骤 3: 启动服务

```bash
# 验证配置语法
docker compose config

# 启动所有服务（后台运行）
docker compose up -d

# 查看服务状态
docker compose ps

# 查看日志（实时）
docker compose logs -f

# 等待看到 "Gitea is running" 消息
# 按 Ctrl+C 退出日志查看
```

**预期输出:**
```
NAME                    STATUS          PORTS
lab12-gitea             Up (healthy)    0.0.0.0:3000->3000/tcp, 0.0.0.0:2222->22/tcp
lab12-gitea-postgres    Up (healthy)    5432/tcp
```

### 步骤 4: 初始 Gitea 配置

1. **打开浏览器访问**: `http://localhost:3000`

2. **完成安装向导**:
   - 数据库配置：大部分会自动填充（从环境变量读取）
   - 站点标题：可以自定义（例如："My Gitea Server"）
   - 服务器域名：`localhost`
   - SSH 服务器域名：`localhost`
   - SSH 端口：`2222`
   - HTTP 端口：`3000`
   - Gitea 基础 URL：`http://localhost:3000/`

3. **创建管理员账户**:
   - 用户名：选择你的管理员用户名
   - 密码：设置强密码
   - 邮箱：输入你的邮箱地址

4. **完成安装**: 点击 "立即安装"

### 步骤 5: SSH 配置

#### 5.1 检查/生成 SSH 密钥

```bash
# 检查是否已有 SSH 密钥
ls -la ~/.ssh/

# 如果没有，生成新的 SSH 密钥（Ed25519 推荐）
ssh-keygen -t ed25519 -C "your_email@example.com"

# 或者使用 RSA（如果系统不支持 Ed25519）
ssh-keygen -t rsa -b 4096 -C "your_email@example.com"

# 查看公钥内容
cat ~/.ssh/id_ed25519.pub
# 或
cat ~/.ssh/id_rsa.pub
```

#### 5.2 在 Gitea 添加 SSH 公钥

1. 登录 Gitea Web UI
2. 点击右上角头像 → **设置** → **SSH / GPG 密钥**
3. 点击 **添加密钥**
4. 将公钥内容粘贴到 **密钥内容** 字段
5. 输入标题（例如："My MacBook"）
6. 点击 **添加密钥**

#### 5.3 测试 SSH 连接

```bash
# 测试 SSH 认证
ssh -T git@localhost -p 2222

# 预期输出:
# Hi there, <username>! You've successfully authenticated...
```

#### 5.4 创建测试仓库

1. 在 Gitea Web UI 中点击 **+** → **新建仓库**
2. 输入仓库名称（例如："test-repo"）
3. 选择是否初始化 README
4. 点击 **创建仓库**

#### 5.5 通过 SSH 克隆和推送

```bash
# 克隆仓库（使用 SSH URL）
git clone ssh://git@localhost:2222/<username>/test-repo.git
cd test-repo

# 创建测试文件
echo "# Test Repository" > README.md
git add README.md
git commit -m "Initial commit"
git push origin main

# 验证推送成功
# 在 Gitea Web UI 中刷新页面，应该看到新文件
```

## 测试

### 测试 1: Web UI 可访问性

```bash
curl -I http://localhost:3000

# 预期输出:
# HTTP/1.1 200 OK
# 或
# HTTP/1.1 302 Found (重定向到登录页)
```

### 测试 2: SSH 端口可访问性

```bash
# 检查端口是否开放
nc -zv localhost 2222

# 预期输出:
# Connection to localhost port 2222 [tcp/*] succeeded!
```

### 测试 3: 容器健康状态

```bash
docker compose ps

# 预期输出: 两个容器都显示 "Up (healthy)"
```

### 测试 4: 数据持久化

```bash
# 停止容器
docker compose down

# 重新启动
docker compose up -d

# 等待服务启动
sleep 30

# 验证 Web UI 仍然可访问
curl -I http://localhost:3000

# 验证数据仍然存在（登录 Gitea，检查之前的仓库）
```

### 测试 5: Git 操作

```bash
# 克隆仓库
git clone ssh://git@localhost:2222/<username>/test-repo.git

# 修改文件
cd test-repo
echo "New content" >> test.txt
git add test.txt
git commit -m "Test commit"
git push origin main

# 验证推送成功
```

### 测试 6: 卷数据检查

```bash
# 列出 Docker 卷
docker volume ls | grep gitea

# 查看卷详细信息
docker volume inspect lab12_-gitea_postgres-data
docker volume inspect lab12_-gitea_gitea-data

# 查看卷使用情况
docker system df -v | grep gitea
```

## 故障排除

### 问题 1: Docker daemon 未运行

**症状:**
```
Cannot connect to the Docker daemon at unix:///Users/Zhuanz/.docker/run/docker.sock
```

**原因:**
Docker Desktop 没有启动。

**解决方案:**
1. 打开 Docker Desktop 应用程序
2. 等待 Docker 完全启动（状态栏显示 "Docker Desktop is running"）
3. 重新运行 `docker compose up -d`

### 问题 2: Gitea 无法连接数据库

**症状:**
```
dial tcp: lookup db on 127.0.0.11:53: no such host
```
或
```
authentication failed for user "gitea"
```

**原因:**
- 数据库密码不匹配
- 环境变量配置错误
- 数据库服务未启动

**解决方案:**
1. 检查 `.env` 文件中 `POSTGRES_PASSWORD` 和 `GITEA_DB_PASSWORD` 是否完全一致
2. 验证数据库容器是否运行: `docker compose ps`
3. 查看数据库日志: `docker compose logs db`
4. 如果问题持续，删除卷并重新创建:
   ```bash
   docker compose down -v
   docker compose up -d
   ```

### 问题 3: 端口已被占用

**症状:**
```
Error: bind: address already in use
```

**原因:**
端口 3000 或 2222 已被其他程序使用。

**解决方案:**
1. 查找占用端口的进程:
   ```bash
   # Mac 系统
   lsof -i :3000
   lsof -i :2222
   ```
2. 停止占用端口的程序，或修改 `docker-compose.yml` 中的端口映射
3. 例如，将 3000 改为 3001: `"3001:3000"`

### 问题 4: SSH 连接被拒绝

**症状:**
```
ssh: connect to host localhost port 2222: Connection refused
```

**原因:**
- Gitea 容器未启动
- 端口映射配置错误
- SSH 服务未在容器内启动

**解决方案:**
1. 检查容器状态: `docker compose ps`
2. 查看 Gitea 日志: `docker compose logs gitea`
3. 验证端口映射: `docker compose ps` 应该显示 `0.0.0.0:2222->22/tcp`
4. 确保 Gitea 配置中 SSH 端口设置为 2222

### 问题 5: 时区不正确（Mac 系统）

**症状:**
Git 提交时间显示不正确。

**原因:**
Mac 系统没有 `/etc/timezone` 文件，只有 `/etc/localtime`。

**解决方案:**
在 `docker-compose.yml` 中只挂载 `/etc/localtime`:
```yaml
volumes:
  - /etc/localtime:/etc/localtime:ro
```
不要挂载 `/etc/timezone`（Mac 系统不存在此文件）。

### 问题 6: 权限问题

**症状:**
```
Permission denied: /data/gitea
```

**原因:**
Gitea 容器以错误的 UID/GID 运行。

**解决方案:**
1. 检查 Mac 系统的 UID/GID: `id -u` 和 `id -g`
2. 在 `.env` 文件中设置正确的值:
   ```
   USER_UID=502
   USER_GID=20
   ```
3. 重新创建容器: `docker compose down && docker compose up -d`

## 安全考虑

1. **密码安全**:
   - 使用强密码（至少 32 字符）
   - 定期更换密码
   - 不要在代码中硬编码密码

2. **环境变量**:
   - `.env` 文件已添加到 `.gitignore`
   - 不要将 `.env` 文件提交到 Git
   - 使用 `.env.example` 作为模板

3. **网络隔离**:
   - PostgreSQL 端口不暴露到主机
   - 使用自定义 Docker 网络隔离服务
   - 仅暴露必要的端口（3000 和 2222）

4. **非 root 用户**:
   - Gitea 以非 root 用户运行（UID/GID 配置）
   - 减少安全风险

5. **数据备份**:
   - 定期备份 Docker 卷
   - 使用 `docker volume` 命令导出数据

## 常用命令

```bash
# 启动服务
docker compose up -d

# 停止服务
docker compose down

# 停止并删除卷（⚠️ 会删除所有数据）
docker compose down -v

# 查看日志
docker compose logs -f
docker compose logs gitea
docker compose logs db

# 查看服务状态
docker compose ps

# 进入容器（调试用）
docker compose exec gitea sh
docker compose exec db psql -U gitea -d gitea

# 重启服务
docker compose restart

# 更新配置后重新加载
docker compose up -d --force-recreate
```

## 学习总结

### 1. Docker Compose 架构设计

通过这个项目，我深入理解了 Docker Compose 的多容器应用架构。学会了如何设计服务之间的依赖关系，使用 `depends_on` 和 `healthcheck` 确保服务按正确顺序启动。特别是理解了为什么数据库必须先启动并健康检查通过后，应用服务才能启动。这在实际生产环境中非常重要，避免了应用启动时连接数据库失败的问题。

### 2. 环境变量管理和安全实践

学会了使用环境变量来管理配置，特别是敏感信息如密码。通过 `.env` 文件和 `.env.example` 模板，实现了配置的灵活性和安全性。理解了为什么不能在代码中硬编码密码，以及如何使用 `.gitignore` 防止敏感文件被提交到版本控制。这是 DevOps 实践中的基础安全要求。

### 3. 数据持久化和卷管理

理解了 Docker 卷的概念和重要性。通过命名卷实现了数据的持久化存储，即使容器被删除和重新创建，数据仍然保留。学会了如何配置卷，以及如何验证数据持久化是否正常工作。这对于生产环境至关重要，因为数据丢失是不可接受的。

### 4. 网络配置和服务发现

掌握了 Docker Compose 的网络配置，理解了为什么容器间通信要使用服务名而不是 localhost 或 IP 地址。学会了如何创建自定义网络，以及 Docker 的 DNS 解析机制如何工作。这让我理解了微服务架构中服务发现的基本原理。

### 5. 端口映射和冲突处理

学会了如何正确配置端口映射，特别是处理端口冲突的情况。理解了为什么 SSH 端口要映射到 2222 而不是 22（避免与系统 SSH 冲突）。这在实际部署中经常遇到，需要仔细规划端口使用。

### 6. 跨平台适配

在 Mac 系统上部署时，遇到了时区文件的差异。Mac 系统没有 `/etc/timezone` 文件，只有 `/etc/localtime`。这让我学会了如何适配不同操作系统的差异，这是 DevOps 工程师需要具备的重要技能。

### 7. 故障排除和调试技能

通过解决各种问题（数据库连接失败、端口冲突、权限问题等），提高了故障排除能力。学会了使用 `docker compose logs` 查看日志，使用 `docker compose ps` 检查状态，以及如何系统地诊断问题。这些技能在实际工作中非常宝贵。

### 8. 文档编写的重要性

完成了完整的 README 文档，包括部署步骤、测试方法、故障排除等。这让我理解了好的文档对于项目维护和团队协作的重要性。清晰的文档可以大大减少部署和运维的难度。

总的来说，这个项目让我从理论到实践全面掌握了 Docker Compose 的使用，理解了容器化应用部署的完整流程，为将来从事 DevOps 工作打下了坚实的基础。
