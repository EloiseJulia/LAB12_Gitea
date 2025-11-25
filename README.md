# Lab12 - Gitea 自建 Git 服务器

**学生：** Michael Yu  
**学号：** 2023902046  
**日期：** 2025-11-24

---

## 项目简介

本项目通过 Docker Compose 在本地部署一套 Gitea + PostgreSQL 的自建 Git 服务，满足课程 Lab12 的所有要求：Web UI 暴露在 `http://localhost:3000`，SSH Git 操作通过 `localhost:2222`，后台数据库使用 PostgreSQL 并保持数据持久化。核心目标是练习生产级多容器编排、健康检查、端口映射、卷管理和文档化部署流程。

---

## 架构概览

- **Gitea 应用**：官方 `gitea/gitea:1.22-rootless` 镜像，提供 Web UI、SSH、用户管理与仓库托管功能。
- **PostgreSQL 数据库**：官方 `postgres:15-alpine` 镜像，提供 Gitea 所需的后台存储。
- **网络**：自定义 `gitea-net` 网桥网络，Gitea 通过服务名 `db` 访问数据库。
- **持久化卷**：
  - `postgres-data` → `/var/lib/postgresql/data`
  - `gitea-data` → `/var/lib/gitea`
- **端口**：
  - `3000:3000` (HTTP)
  - `2222:22` (SSH)
  - 数据库端口仅在容器内部使用 `5433`，不暴露给宿主机。

---

## 部署步骤

### 1. 先决条件

- macOS / Linux，已安装 Docker Engine + Docker Compose v2
- 至少 4 GB 可用内存、10 GB 磁盘
- Git、OpenSSH Client、curl、nc

### 2. 克隆与分支

```bash
git clone https://gitee.com/professor_baptiste/lab12_-gitea.git
cd lab12_-gitea
git checkout 2023902046
```

### 3. 准备环境变量

```bash
cp env.example env
nano env   # 修改密码/端口等敏感信息
```

需确保 PostgreSQL 与 Gitea 的账号、密码、数据库名完全一致；`POSTGRES_PORT` 与 `GITEA_DB_HOST` 内的端口也要同步。

### 4. 启动服务

```bash
docker compose config         # 语法校验
docker compose up -d
docker compose ps
docker compose logs -f gitea  # 等待 “Starting server on” 日志
```

### 5. Web 首次初始化

1. 浏览器访问 `http://localhost:3000`
2. 检查数据库配置是否自动填充（若未填充，可手动输入 env 中的值）
3. 设置站点标题（示例：`CHU Gitea`）
4. 创建管理员账号（建议使用学校邮箱）
5. 完成初始化后，登录后台确认系统状态

### 6. 配置 SSH

```bash
ssh-keygen -t ed25519 -C "michael@chu.edu"
cat ~/.ssh/id_ed25519.pub
```

1. 在 Gitea → Settings → SSH / GPG Keys 中添加公钥
2. 测试连接：`ssh -T git@localhost -p 2222`
3. 创建测试仓库 `hello-gitea`
4. 克隆并推送：

```bash
git clone ssh://git@localhost:2222/<你的用户名>/hello-gitea.git
cd hello-gitea
echo "# hello" > README.md
git add README.md
git commit -m "Initial commit"
git push origin main
```

---

## 测试用例

| 测试 | 命令 | 期望结果 |
| ---- | ---- | -------- |
| Web 探活 | `curl -I http://localhost:3000` | HTTP 200/302 |
| SSH 端口 | `nc -zv localhost 2222` | succeeded |
| Git SSH 登录 | `ssh -T git@localhost -p 2222` | 欢迎语 |
| 仓库克隆 | `git clone ssh://git@localhost:2222/...` | 成功 |
| 持久化 | `docker compose down && docker compose up -d` | 仓库仍存在 |
| 卷检查 | `docker volume ls | grep gitea` | 两个卷存在 |

---

## 故障排查记录

1. **pg_isready 报错 “connection refused”**  
   - *原因*：将 PostgreSQL 监听端口改为 5433 后忘记同步 healthcheck。  
   - *解决*：在 `docker-compose.yml` 的 healthcheck 命令中加入 `-p ${POSTGRES_PORT}` 并重新启动。

2. **`docker compose config` 缩进错误**  
   - *原因*：`depends_on` 部分缩进 2 个空格导致 YAML 解析失败。  
   - *解决*：统一使用 2 空格缩进并通过 `yamllint` 自检。

3. **SSH `Permission denied (publickey)`**  
   - *原因*：Gitea 默认关闭 SSH 公钥时未添加用户密钥。  
   - *解决*：将 `~/.ssh/id_ed25519.pub` 写入 Gitea 用户设置，同时确认 `ssh -T` 命令使用 `-p 2222`。

---

## 安全实践

- 不提交 `.env`，只提供 `env.example` 模板
- Gitea 使用 rootless 镜像 + UID/GID 1000，降低容器权限
- 数据库端口仅在容器网络内可见，减少暴露面
- 强制通过 SSH 2222 推送，避免系统 SSH 端口冲突
- 挂载宿主机时区文件，确保审计日志时间准确

---

## 学习总结

1. **服务依赖与健康检查**：通过 `depends_on.condition=service_healthy` 明白了 Compose 中应用级健康检查的必要性；只有当 PostgreSQL 真正能接受连接时再启动 Gitea，极大减少了无意义的重启。

2. **SSH 端口透传**：此前一直以为容器内外端口必须一致，这次实践让我明白 `host:container` 映射的灵活性，并学会了在 README 中明确告诉使用者 clone URL 的格式。

3. **文档驱动部署**：严格按照课程要求输出 PLAN、README、测试与排障部分，逼迫自己把所有假设写出来，排错时更高效，也方便助教复现。

---

## 清理命令

```bash
docker compose down
docker compose down -v   # 若需要清理数据
rm -rf postgres-data gitea-data
```

完成以上步骤即可开始测试或提交。希望这份部署指南能帮助你快速搭建可用的 Gitea 实例。祝实验顺利！🚀
