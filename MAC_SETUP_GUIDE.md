# Mac 上配置 Gitea 环境完整指南

本指南将帮助你在 Mac 上从头开始配置 Gitea 环境。

## 第一步：安装 Docker Desktop for Mac

### 1.1 下载 Docker Desktop

1. 访问 Docker 官网：https://www.docker.com/products/docker-desktop/
2. 点击 "Download for Mac"
3. 选择适合你 Mac 的版本：
   - **Apple Silicon (M1/M2/M3)**: 选择 "Mac with Apple Silicon"
   - **Intel Mac**: 选择 "Mac with Intel chip"

### 1.2 安装 Docker Desktop

1. 打开下载的 `.dmg` 文件
2. 将 Docker 图标拖拽到 Applications 文件夹
3. 打开 Applications 文件夹，双击 Docker 图标启动
4. 按照提示完成安装（可能需要输入管理员密码）

### 1.3 验证 Docker 安装

打开终端（Terminal），运行以下命令：

```bash
# 检查 Docker 版本
docker --version

# 检查 Docker Compose 版本
docker compose version

# 检查 Docker 是否运行
docker ps
```

如果看到版本信息且没有错误，说明安装成功。

## 第二步：配置项目环境

### 2.1 进入项目目录

```bash
cd ~/Desktop/lab12_-gitea
```

### 2.2 创建环境变量文件

```bash
# 从模板创建 .env 文件
cp .env.example .env
```

### 2.3 编辑 .env 文件

使用你喜欢的编辑器（如 VS Code、nano、vim）编辑 `.env` 文件：

```bash
# 使用 VS Code 编辑
code .env

# 或使用 nano 编辑
nano .env
```

确保 `.env` 文件包含以下内容（根据你的需要修改密码）：

```bash
# Gitea Database Configuration
GITEA_DB_USER=gitea
GITEA_DB_PASSWD=your_secure_password_here
GITEA_DB_NAME=gitea

# Gitea Server Configuration
GITEA_ROOT_URL=http://localhost:3000/
GITEA_HTTP_PORT=3000
GITEA_SSH_PORT=2222
GITEA_APP_NAME=Gitea

# User Configuration
USER_UID=1000
USER_GID=1000

# Timezone
TZ=Asia/Shanghai
```

**重要**: 将 `your_secure_password_here` 替换为强密码（建议包含大小写字母、数字和特殊字符）。

## 第三步：启动 Gitea 服务

### 3.1 检查端口占用

```bash
# 检查 3000 端口是否被占用
lsof -i :3000

# 检查 2222 端口是否被占用
lsof -i :2222
```

如果端口被占用，可以：
- 停止占用端口的程序
- 或在 `.env` 文件中修改端口号

### 3.2 启动服务

```bash
# 启动所有服务（后台运行）
docker compose up -d

# 或者使用 Makefile（如果可用）
make up
```

### 3.3 等待服务启动

```bash
# 等待数据库和 Gitea 完全启动（约 60 秒）
sleep 60

# 查看服务状态
docker compose ps

# 查看 Gitea 日志
docker compose logs -f gitea
```

应该看到两个容器都是 `Up (healthy)` 状态。

## 第四步：访问和配置 Gitea

### 4.1 打开 Gitea 安装页面

在浏览器中打开：`http://localhost:3000`

### 4.2 完成安装向导

在安装页面中：

1. **数据库设置**（应该已自动填充）：
   - Database Type: PostgreSQL
   - Host: `db:5432`
   - Username: `gitea`（或你在 .env 中设置的）
   - Password: 你在 .env 中设置的密码
   - Database Name: `gitea`（或你在 .env 中设置的）

2. **一般设置**：
   - Site Title: 可以保持默认或自定义
   - Repository Root Path: `/var/lib/gitea/git/repositories`（默认）
   - Git LFS Root Path: `/var/lib/gitea/git/lfs`（默认）

3. **可选设置**（重要！）：
   - 展开 "Server and Third-Party Service Settings"
   - **确保 "Disable Self-Registration" 选项未选中**（允许用户注册）
   - 其他选项可以保持默认

4. **管理员账号设置**：
   - 可以选择创建管理员账号，或者留空（第一个注册的用户将自动成为管理员）

5. 点击 **"Install Gitea"** 按钮

### 4.3 如果安装后连接重置

如果点击安装后出现连接重置，运行以下命令查看日志：

```bash
# 查看完整日志
docker compose logs gitea | tail -50

# 查看错误
docker compose logs gitea | grep -i error
```

## 第五步：验证安装

### 5.1 检查服务状态

```bash
# 查看容器状态
docker compose ps

# 查看端口映射
docker port lab12-gitea

# 查看网络
docker network ls | grep gitea
```

### 5.2 测试 Web 访问

```bash
# 使用 curl 测试
curl -I http://localhost:3000

# 应该返回 HTTP 200 或 302
```

### 5.3 在浏览器中访问

打开浏览器访问：`http://localhost:3000`

应该能看到 Gitea 的登录或注册页面。

## 常用命令

### 启动和停止

```bash
# 启动服务
docker compose up -d

# 停止服务（保留数据）
docker compose down

# 停止服务并删除数据卷（谨慎使用！）
docker compose down -v

# 重启服务
docker compose restart
```

### 查看日志

```bash
# 查看 Gitea 日志
docker compose logs -f gitea

# 查看数据库日志
docker compose logs -f db

# 查看所有日志
docker compose logs -f
```

### 管理数据

```bash
# 查看数据卷
docker volume ls

# 查看数据卷详情
docker volume inspect lab12_-gitea_gitea_data
docker volume inspect lab12_-gitea_postgres_data

# 备份数据卷（可选）
docker run --rm -v lab12_-gitea_gitea_data:/data -v $(pwd):/backup alpine tar czf /backup/gitea-backup.tar.gz /data
```

## 故障排除

### 问题 1: Docker 无法启动

**症状**: `docker ps` 命令失败

**解决方案**:
1. 检查 Docker Desktop 是否在运行（查看菜单栏的 Docker 图标）
2. 重启 Docker Desktop
3. 检查系统资源（内存、磁盘空间）

### 问题 2: 端口被占用

**症状**: 启动时提示端口已被占用

**解决方案**:
```bash
# 查找占用端口的进程
lsof -i :3000
lsof -i :2222

# 停止占用进程或修改 .env 中的端口号
```

### 问题 3: 容器启动失败

**症状**: `docker compose ps` 显示容器状态不是 `Up`

**解决方案**:
```bash
# 查看详细日志
docker compose logs gitea
docker compose logs db

# 检查环境变量
docker compose config

# 重新创建容器
docker compose down
docker compose up -d
```

### 问题 4: 数据库连接失败

**症状**: Gitea 无法连接到数据库

**解决方案**:
1. 检查 `.env` 文件中的数据库配置
2. 确保 `GITEA_DB_PASSWD` 和 `POSTGRES_PASSWORD` 一致
3. 等待数据库完全启动（至少 30 秒）

### 问题 5: 安装后连接重置

**症状**: 点击安装后浏览器显示连接重置

**解决方案**:
```bash
# 查看安装日志
docker compose logs gitea | tail -100

# 检查配置文件
docker compose exec gitea ls -la /data/gitea/conf/

# 如果配置文件有问题，清理并重新安装
docker compose down -v
docker compose up -d
```

## 下一步

安装成功后，你可以：

1. **创建第一个仓库**
2. **配置 SSH 密钥**（用于 Git 推送）
3. **创建组织**
4. **配置 Webhook**

## 参考资源

- [Docker Desktop 文档](https://docs.docker.com/desktop/)
- [Gitea 官方文档](https://docs.gitea.com/)
- [Docker Compose 文档](https://docs.docker.com/compose/)

---

**提示**: 如果遇到问题，首先查看日志：`docker compose logs -f gitea`

