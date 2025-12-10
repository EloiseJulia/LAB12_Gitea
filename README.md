# LAB12 - Gitea 自托管 Git 服务 + Movie API 项目

- student id: 2023901701
- name : Ben

本项目包含两个主要部分：
1. **Gitea 自托管 Git 服务** - 使用 Docker Compose 部署的完整 Git 代码托管平台
2. **Movie API 项目** - 完整的电影评分 API 系统，包含后端、前端和 CI/CD 流程

---

## 📁 项目结构

```
lab12_-gitea/
├── docker-compose.yml          # Gitea 服务部署配置
├── .env.example                # 环境变量模板
├── README.md                   # 本文档
├── PLAN.md                     # 架构规划文档
├── .gitea/
│   └── workflows/
│       └── 2023901701.yaml     # CI/CD 流程配置
└── movie-api/                  # Movie API 项目
    ├── src/                    # 后端 Spring Boot 代码
    ├── frontend/               # 前端 Vue.js 代码
    ├── Dockerfile              # 后端容器化配置
    ├── docker-compose.yml      # Movie API 服务编排
    └── README.md               # Movie API 详细文档
```

---

## 🚀 Part 1: Gitea 自托管 Git 服务

### 系统架构

```
┌─────────────────────────────────────────┐
│         Docker Network: gitea-net       │
│                                         │
│  ┌──────────────┐    ┌──────────────┐  │
│  │   Gitea      │───▶│  PostgreSQL  │  │
│  │   App        │    │   Database   │  │
│  │  (3000/2222) │    │    (5432)    │  │
│  └──────────────┘    └──────────────┘  │
│         │                    │          │
│      gitea-data        postgres-data   │
│      (volume)            (volume)       │
└─────────────────────────────────────────┘
```

### 快速开始

#### 1. 准备环境变量

```bash
# 复制环境变量模板
cp .env.example .env

# 编辑 .env 文件，设置安全的密码
nano .env
```

`.env` 文件示例：
```ini
# PostgreSQL
POSTGRES_USER=gitea
POSTGRES_PASSWORD=your_secure_password_here
POSTGRES_DB=gitea

# Gitea Database Config
GITEA__database__DB_TYPE=postgres
GITEA__database__HOST=db:5432
GITEA__database__NAME=gitea
GITEA__database__USER=gitea
GITEA__database__PASSWD=your_secure_password_here

# Gitea Server
GITEA__server__ROOT_URL=http://localhost:3000/
GITEA__server__SSH_PORT=2222
GITEA__server__DOMAIN=localhost
GITEA__server__SSH_LISTEN_PORT=22

# Security (Run as non-root)
USER_UID=1000
USER_GID=1000
```

⚠️ **重要**：确保 `POSTGRES_PASSWORD` 和 `GITEA__database__PASSWD` 一致！

#### 2. 启动 Gitea 服务

```bash
# 启动服务（会自动等待数据库就绪）
docker compose up -d

# 查看日志
docker compose logs -f

# 检查服务状态
docker compose ps
```

#### 3. 初始化 Gitea

1. 访问 http://localhost:3000
2. 首次访问会显示安装页面
3. 数据库配置已通过环境变量自动设置
4. 设置管理员账号
5. 完成安装

#### 4. 使用 Gitea

- **Web 界面**: http://localhost:3000
- **SSH 克隆**: `git clone ssh://git@localhost:2222/username/repo.git`
- **HTTP 克隆**: `git clone http://localhost:3000/username/repo.git`

### 管理命令

```bash
# 停止服务
docker compose stop

# 启动服务
docker compose start

# 重启服务
docker compose restart

# 停止并删除容器（数据保留）
docker compose down

# 停止并删除容器和卷（数据也删除）
docker compose down -v

# 查看日志
docker compose logs gitea
docker compose logs db
```

---

## 🎬 Part 2: Movie API 项目

### 项目概览

一个生产级的电影评分 REST API 系统，包含：

- **后端**: Spring Boot 3.x + PostgreSQL + JWT 认证
- **前端**: Vue.js 3 + Vite（暗黑主题）
- **容器化**: Docker + Docker Compose
- **CI/CD**: Gitea Actions 自动化流程
- **测试**: JUnit + JaCoCo 覆盖率报告
- **文档**: Swagger/OpenAPI

### 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.x |
| 数据库 | PostgreSQL 16 |
| 数据迁移 | Flyway |
| 安全认证 | JWT (JSON Web Token) |
| API 文档 | Swagger/OpenAPI |
| 测试框架 | JUnit 5 + Mockito |
| 测试覆盖 | JaCoCo |
| 前端框架 | Vue.js 3 + Vite |
| 前端服务器 | Nginx |
| 容器化 | Docker + Docker Compose |
| CI/CD | Gitea Actions |

### 快速启动 Movie API

```bash
# 进入项目目录
cd movie-api

# 启动所有服务（后端 + 数据库 + 前端）
docker compose up --build

# 访问服务
# - 前端界面: http://localhost:3002
# - 后端 API: http://localhost:8080
# - API 文档: http://localhost:8080/swagger-ui.html
```

### API 功能特性

#### ✅ 已实现的功能

- [x] RESTful API 设计
- [x] JWT 身份认证
- [x] 用户注册/登录
- [x] 电影信息管理
- [x] 电影评分系统
- [x] 平均评分计算
- [x] 全局异常处理
- [x] Swagger API 文档
- [x] 数据库迁移管理
- [x] 单元测试 + 集成测试
- [x] 测试覆盖率报告
- [x] Vue.js 前端界面
- [x] Docker 容器化
- [x] CI/CD 自动化

#### 🔐 API 端点

**公开端点**（无需认证）:
- `POST /api/auth/register` - 注册新用户
- `POST /api/auth/login` - 用户登录，获取 JWT token
- `GET /api/movies` - 获取所有电影
- `GET /api/movies/{id}` - 获取指定电影
- `GET /api/movies/{id}/average` - 获取电影平均评分
- `GET /api/ratings/movie/{id}` - 获取电影所有评分

**受保护端点**（需要 JWT token）:
- `POST /api/ratings` - 添加新评分 🔒

### CI/CD 流程

Gitea Actions 自动化流程配置在 `.gitea/workflows/2023901701.yaml`：

```yaml
触发条件: 推送到 2023901701 分支

jobs:
  1. build   - 编译项目
  2. test    - 运行测试 + 生成覆盖率报告
  3. package - 构建 Docker 镜像（后端 + 前端）
```

**使用流程**:
```bash
# 在 Gitea 中创建项目并推送代码
git remote add origin http://localhost:3000/your-username/movie-api.git
git checkout -b 2023901701
git push -u origin 2023901701

# 推送后会自动触发 CI/CD 流程
# 在 Gitea 界面的 Actions 标签页查看执行结果
```

### 开发指南

#### 本地开发（无需 Docker）

```bash
# 确保已安装 Java 21 和 Maven 3.9+
cd movie-api

# 启动 PostgreSQL（使用 Docker）
docker run -d --name moviedb \
  -e POSTGRES_DB=moviedb \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:16-alpine

# 运行后端
./mvnw spring-boot:run

# 运行测试
./mvnw test

# 生成覆盖率报告
./mvnw test jacoco:report
# 报告位置: target/site/jacoco/index.html
```

#### 前端开发

```bash
cd movie-api/frontend

# 安装依赖
npm install

# 开发服务器
npm run dev

# 构建生产版本
npm run build
```

### 测试

```bash
# 使用 Maven wrapper
./mvnw test

# 使用 Docker（无需本地安装 Java）
docker run --rm \
  -v $(pwd):/app \
  -v ~/.m2:/root/.m2 \
  -w /app \
  maven:3.9-eclipse-temurin-21 \
  mvn test jacoco:report
```

测试覆盖率报告: `target/site/jacoco/index.html`

---

## 📖 详细文档

- **架构规划**: [PLAN.md](PLAN.md) - 系统架构设计和关键问题解答
- **Movie API 文档**: [movie-api/README.md](movie-api/README.md) - API 详细使用文档
- **需求检查**: [movie-api/REQUIREMENTS_CHECK.md](movie-api/REQUIREMENTS_CHECK.md) - 功能需求对照表
- **API 测试**: [movie-api/api-tests.http](movie-api/api-tests.http) - HTTP 测试用例

---

## 🔧 常见问题

### Gitea 相关

**Q: 忘记管理员密码怎么办？**
```bash
docker compose exec -it gitea gitea admin user change-password --username admin --password newpassword
```

**Q: 如何备份数据？**
```bash
# 备份数据库
docker compose exec db pg_dump -U gitea gitea > gitea-backup.sql

# 备份 Gitea 数据
docker compose exec gitea tar czf /data/gitea-data-backup.tar.gz /data/gitea
docker compose cp gitea:/data/gitea-data-backup.tar.gz .
```

**Q: 端口冲突怎么办？**

修改 `docker-compose.yml` 中的端口映射：
```yaml
ports:
  - "8000:3000"  # 改为其他端口
  - "2223:22"    # SSH 端口也可以修改
```

### Movie API 相关

**Q: 数据库连接失败？**

检查 `movie-api/docker-compose.yml` 中的数据库配置是否正确，确保 `DB_PASSWORD` 环境变量设置正确。

**Q: 前端无法连接后端？**

检查 `movie-api/frontend/src/services/api.js` 中的 API 地址配置。

**Q: CI/CD 流程失败？**

查看 Gitea Actions 日志，常见原因：
- Docker 镜像拉取失败
- Maven 依赖下载超时
- 测试用例失败

---

## 🎓 学习要点

本项目展示了以下技能：

1. **容器化技术**: Docker 多阶段构建、Docker Compose 服务编排
2. **数据持久化**: Docker volumes、数据库迁移
3. **服务依赖**: Health checks、启动顺序控制
4. **网络通信**: Docker 网络、服务发现
5. **安全实践**: JWT 认证、非 root 用户运行、环境变量管理
6. **自动化**: CI/CD 流程、自动化测试
7. **API 设计**: RESTful 规范、Swagger 文档
8. **前后端分离**: Vue.js SPA + Spring Boot API
9. **测试驱动**: 单元测试、集成测试、覆盖率分析

---

## 👤 作者

**学号**: 2023901701  
**项目**: Gitea 自托管 + Movie Rating API

---

## 📝 许可证

本项目仅用于学习和教学目的。

---

## 🙏 致谢

- [Gitea](https://gitea.io/) - 轻量级自托管 Git 服务
- [Spring Boot](https://spring.io/projects/spring-boot) - 强大的 Java 应用框架
- [Vue.js](https://vuejs.org/) - 渐进式 JavaScript 框架
- [Docker](https://www.docker.com/) - 容器化平台

---

**最后更新**: 2025-12-10
