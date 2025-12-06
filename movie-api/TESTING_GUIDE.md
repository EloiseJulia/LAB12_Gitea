# Testing Guide - Movie API

## 本地测试步骤

### 1. 测试 JUnit 测试

```bash
cd movie-api
mvn clean test
```

**预期结果：** 26个测试全部通过

### 2. 测试 Docker Compose

#### 步骤 2.1: 创建环境变量文件

```bash
cd movie-api
cp .env.example .env
```

#### 步骤 2.2: 编辑 .env 文件

使用你喜欢的编辑器打开 `.env` 文件，修改以下值：

```env
DB_HOST=db
DB_PORT=5432
DB_NAME=moviedb
DB_USER=movieuser
DB_PASSWORD=your_strong_password_here  # 修改这个！

JWT_SECRET=your_jwt_secret_key_here_at_least_256_bits_long  # 修改这个！
```

**重要：** 
- 使用强密码（至少16个字符）
- JWT_SECRET 必须至少256位（32个字符）

#### 步骤 2.3: 启动服务

```bash
docker compose up --build
```

**预期输出：**
- PostgreSQL 容器启动
- Flyway 迁移执行（创建表）
- Spring Boot 应用启动
- 看到 "Started MovieApplication" 消息

#### 步骤 2.4: 验证 API

打开新终端，测试 API：

```bash
# 测试健康检查
curl http://localhost:8080/swagger-ui.html

# 注册用户
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123",
    "email": "test@example.com"
  }'

# 登录获取token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'

# 使用token访问电影列表（替换YOUR_TOKEN）
curl http://localhost:8080/api/movies \
  -H "Authorization: Bearer YOUR_TOKEN"
```

#### 步骤 2.5: 验证数据持久化

```bash
# 停止容器
docker compose down

# 重新启动
docker compose up

# 验证数据仍然存在（之前创建的用户和电影应该还在）
```

### 3. 测试 Gitea Actions 流水线

#### 步骤 3.1: 确保 Gitea Runner 运行

在你的 Gitea 服务器上（Lab 12 设置），确保 act_runner 正在运行：

```bash
# 在运行 act_runner 的机器上检查
ps aux | grep act_runner
```

如果未运行，启动它：

```bash
cd /path/to/act_runner
./act_runner daemon
```

#### 步骤 3.2: 提交并推送代码

```bash
cd /Users/Zhuanz/Desktop/2025_autumn/lab12_-gitea

# 检查当前分支
git branch

# 确保在正确的分支上
git checkout 2023900907

# 添加所有文件
git add .

# 提交
git commit -m "Add Movie API with tests, Docker, and CI/CD pipeline"

# 推送到 Gitea 服务器
git push origin 2023900907
```

**注意：** 如果你还没有设置 Gitea 远程仓库，需要先添加：

```bash
# 查看当前远程仓库
git remote -v

# 如果没有 Gitea 远程，添加它（替换为你的 Gitea 服务器地址）
git remote add gitea http://your-gitea-server:3000/your-username/lab12_-gitea.git

# 或者如果已经存在，更新 URL
git remote set-url origin http://your-gitea-server:3000/your-username/lab12_-gitea.git
```

#### 步骤 3.3: 查看流水线执行

1. 登录你的 Gitea 服务器
2. 进入 `lab12_-gitea` 仓库
3. 点击 **Actions** 标签
4. 查看流水线执行状态

**预期结果：**
- Build 阶段：Maven 编译成功
- Test 阶段：所有测试通过
- Package 阶段：Docker 镜像构建成功

## 常见问题排查

### Docker 问题

**问题：** `docker compose up` 失败

**检查：**
```bash
# 检查 Docker 是否运行
docker ps

# 查看容器日志
docker compose logs app
docker compose logs db

# 检查端口占用
lsof -i :8080
lsof -i :5432
```

### Gitea Actions 问题

**问题：** 流水线不触发

**检查：**
1. 工作流文件路径：`.gitea/workflows/2023900907.yaml`
2. 分支名称：确保推送到 `2023900907` 分支
3. 文件路径：确保 `movie-api/**` 文件有变化
4. Runner 状态：确保 act_runner 正在运行

**问题：** Runner 找不到

**检查：**
```bash
# 在 Gitea 服务器上检查 runner 标签
# Runner 必须有 "self-hosted" 标签
```

**问题：** Maven 或 Docker 命令未找到

**解决：** Runner 机器上必须安装：
- Java 17
- Maven 3.6+
- Docker

## 验证清单

在提交之前，确保：

- [ ] 所有测试通过：`mvn test` 显示 26/26 通过
- [ ] Docker 可以构建：`docker compose up --build` 成功
- [ ] API 可以访问：`curl http://localhost:8080/swagger-ui.html` 返回页面
- [ ] 数据持久化：重启容器后数据仍然存在
- [ ] `.env` 文件已添加到 `.gitignore`（不会提交）
- [ ] `.env.example` 已提交（模板文件）
- [ ] 工作流文件在正确位置：`.gitea/workflows/2023900907.yaml`

