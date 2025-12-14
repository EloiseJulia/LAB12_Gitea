# Lab 14 考试完整指南

## 📚 考试要求总览

### 核心目标
将你的 **Lab 9 Movie Rating API** 改造成一个**生产就绪**的应用，包含：
1. ✅ **自动化测试**（JUnit 5）
2. ✅ **容器化部署**（Docker Compose）
3. ✅ **CI/CD 流水线**（Gitea Actions）

### 四个部分及分值

#### Part 1: JUnit 测试（25%）
- `MovieService`: 至少 3 个单元测试
- `RatingService`: 至少 3 个单元测试
- `MovieController`: 至少 2 个集成测试
- 异常场景: 至少 2 个错误测试

#### Part 2: Docker Compose（35%）
- 创建 `Dockerfile` 构建 Spring Boot 应用
- 创建 `docker-compose.yml` 包含：
  - `app`: 你的 Java 应用容器
  - `db`: PostgreSQL 或 MySQL 数据库容器
- 使用环境变量配置数据库连接
- 数据持久化（Docker volume）

#### Part 3: CI/CD 流水线（30%）
- 在 `.gitea/workflows/<你的学号>.yaml` 创建流水线
- 三个阶段：Build → Test → Package
- 推送到 Gitea 时自动触发
- 参考 `gitea_china.md` 使用 Gitea 原生语法

#### Part 4: 代码质量（10%）
- 清晰的代码命名
- 完整的 README.md
- 正确的 `.env.example` 和 `.gitignore`

---

## 🚀 在虚拟机中启动 Docker 和 Gitea 的步骤

### 前提条件检查

1. **确认你在虚拟机中**
   ```bash
   # 检查是否在虚拟机
   hostname
   ```

2. **确认 Docker 已安装**
   ```bash
   docker --version
   docker compose version
   ```

### 步骤 1: 启动 Docker 服务

#### 在 Linux 虚拟机中：

```bash
# 1. 检查 Docker 服务状态
sudo systemctl status docker

# 2. 如果 Docker 未运行，启动它
sudo systemctl start docker

# 3. 设置 Docker 开机自启（可选）
sudo systemctl enable docker

# 4. 验证 Docker 运行正常
docker ps
```

#### 如果遇到权限问题：

```bash
# 将当前用户添加到 docker 组（需要重新登录）
sudo usermod -aG docker $USER

# 或者每次使用 sudo
sudo docker ps
```

### 步骤 2: 进入项目目录

```bash
cd /Users/majorkan3/Desktop/lab12_-gitea
# 或者你的项目实际路径
```

### 步骤 3: 检查配置文件

```bash
# 确认 .env 文件存在
ls -la .env

# 如果没有，从 .env.example 复制
cp .env.example .env

# 查看配置（确认端口和 URL）
cat .env
```

### 步骤 4: 启动 Gitea 服务

```bash
# 方法 1: 使用 Makefile（推荐）
make up

# 方法 2: 直接使用 docker compose
docker compose up -d

# 方法 3: 如果需要查看日志
docker compose up
```

### 步骤 5: 检查服务状态

```bash
# 检查容器是否运行
make status
# 或
docker compose ps

# 查看 Gitea 日志
make logs
# 或
docker compose logs -f gitea
```

### 步骤 6: 创建管理员账号

```bash
# 使用 Makefile 创建管理员
make admin

# 这会使用 .env 中的配置创建管理员：
# GITEA_ADMIN_USERNAME=lab12-admin
# GITEA_ADMIN_PASSWORD=ChangeMe123!
```

### 步骤 7: 访问 Gitea Web 界面

1. **在虚拟机中**：
   - 打开浏览器访问：`http://localhost:3000`

2. **从宿主机访问虚拟机**：
   - 需要知道虚拟机的 IP 地址
   ```bash
   # 查看虚拟机 IP
   ip addr show
   # 或
   hostname -I
   ```
   - 然后访问：`http://<虚拟机IP>:3000`

3. **登录信息**（从 .env）：
   - 用户名：`lab12-admin`
   - 密码：`ChangeMe123!`

### 步骤 8: 验证 Gitea 正常工作

1. 登录后，创建一个测试仓库
2. 尝试推送代码到 Gitea
3. 检查 Actions 功能是否可用

---

## 🔧 常见问题排查

### 问题 1: Docker 服务无法启动

```bash
# 检查 Docker 服务状态
sudo systemctl status docker

# 查看详细错误
sudo journalctl -u docker.service

# 重启 Docker
sudo systemctl restart docker
```

### 问题 2: 端口 3000 被占用

```bash
# 检查端口占用
sudo lsof -i :3000
# 或
sudo netstat -tulpn | grep 3000

# 修改 .env 中的端口
# GITEA_HTTP_PORT=3001  # 改为其他端口
```

### 问题 3: 容器启动失败

```bash
# 查看所有容器状态
docker ps -a

# 查看失败容器的日志
docker logs lab12-gitea
docker logs lab12-gitea-db

# 重新启动
docker compose down
docker compose up -d
```

### 问题 4: 无法访问 Gitea Web 界面

1. **检查容器是否运行**：
   ```bash
   docker compose ps
   ```

2. **检查端口映射**：
   ```bash
   docker port lab12-gitea
   ```

3. **检查防火墙**（如果在虚拟机）：
   ```bash
   # Ubuntu/Debian
   sudo ufw status
   sudo ufw allow 3000/tcp
   
   # CentOS/RHEL
   sudo firewall-cmd --list-ports
   sudo firewall-cmd --add-port=3000/tcp --permanent
   sudo firewall-cmd --reload
   ```

---

## 📋 完整启动检查清单

- [ ] Docker 服务已启动
- [ ] 进入项目目录
- [ ] `.env` 文件存在且配置正确
- [ ] 运行 `make up` 或 `docker compose up -d`
- [ ] 容器状态正常（`docker compose ps`）
- [ ] 创建管理员账号（`make admin`）
- [ ] 可以访问 `http://localhost:3000` 或 `http://<虚拟机IP>:3000`
- [ ] 可以登录 Gitea
- [ ] 可以创建仓库

---

## 🎯 下一步：开始考试项目

Gitea 启动成功后，你需要：

1. **在 Gitea 上创建新仓库**（用于考试项目）
2. **创建 `movie-api/` 目录**（你的考试项目）
3. **开始开发**：
   - 先写 JUnit 测试
   - 再配置 Docker
   - 最后设置 CI/CD 流水线

---

## 📞 需要帮助？

如果遇到问题：
1. 查看容器日志：`docker compose logs`
2. 检查 `.env` 配置
3. 确认 Docker 服务正常运行
4. 查看 README.md 中的故障排除部分

