# 项目结构说明

## 最终提交结构

根据期末作业要求（Subject.md），最终提交的 `lab12_-gitea` 文件夹结构应该是：

```
lab12_-gitea/                          ← 根目录（Lab 12 的 Gitea 服务器配置）
├── .gitea/                            ← Gitea Actions 工作流
│   └── workflows/
│       └── 2023902046.yaml            ← CI/CD 流水线（使用你的学号）
│
├── movie-api/                          ← 期末作业项目目录 ⭐
│   ├── reservation-api/                ← Spring Boot 项目源代码
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/...           ← Java 源代码
│   │   │   │   └── resources/
│   │   │   │       ├── application.yml
│   │   │   │       └── application-prod.yml
│   │   │   └── test/                  ← JUnit 测试
│   │   │       └── java/...
│   │   └── pom.xml                    ← Maven 配置文件
│   │
│   ├── Dockerfile                     ← Docker 镜像构建文件 ⭐
│   ├── docker-compose.yml             ← Docker Compose 配置 ⭐
│   ├── .dockerignore                  ← Docker 构建忽略文件
│   ├── .env.example                   ← 环境变量模板 ⭐
│   ├── .gitignore                     ← Git 忽略文件
│   └── README.md                      ← 项目说明文档
│
├── docker-compose.yml                 ← Lab 12 的 Gitea 服务器配置（保留）
├── PLAN.md                            ← Lab 12 的计划文档（保留）
├── README.md                          ← Lab 12 的说明文档（保留）
└── README.en.md                       ← Lab 12 的英文说明（保留）
```

## 关键点说明

### 1. Docker 文件位置
- ✅ **Dockerfile** 在 `movie-api/` 目录下
- ✅ **docker-compose.yml** 在 `movie-api/` 目录下
- ✅ **.env.example** 在 `movie-api/` 目录下

### 2. 源代码位置
- ✅ Spring Boot 源代码在 `movie-api/reservation-api/` 目录下
- ✅ 这是历史遗留结构，保持不变

### 3. Dockerfile 构建上下文
- Dockerfile 的构建上下文是 `movie-api/` 目录
- 在 Dockerfile 中使用 `COPY reservation-api/pom.xml .` 来复制文件
- 这样可以在不移动源代码的情况下正确构建

### 4. 运行方式

```bash
# 进入 movie-api 目录
cd lab12_-gitea/movie-api

# 启动 Docker Compose
docker compose up --build
```

### 5. CI/CD 工作流
- 工作流文件：`.gitea/workflows/2023902046.yaml`
- 工作流需要处理 `movie-api/` 子目录
- 构建和测试命令需要在 `movie-api/reservation-api/` 目录下执行

## 为什么这样设计？

1. **符合作业要求**：Subject.md 明确要求 Docker 文件在 `movie-api/` 目录
2. **保持源代码结构**：不需要移动大量源代码文件
3. **清晰的职责分离**：
   - `movie-api/` = 部署配置（Docker, CI/CD）
   - `movie-api/reservation-api/` = 源代码

## 验证清单

提交前请确认：

- [ ] `movie-api/Dockerfile` 存在
- [ ] `movie-api/docker-compose.yml` 存在
- [ ] `movie-api/.env.example` 存在（或 `env.example`）
- [ ] `movie-api/.gitignore` 包含 `.env`
- [ ] `.gitea/workflows/2023902046.yaml` 存在
- [ ] 本地测试：`cd movie-api && docker compose up --build` 成功
- [ ] CI/CD 流水线在 Gitea 上运行成功

