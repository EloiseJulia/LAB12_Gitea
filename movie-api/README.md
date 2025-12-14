# Movie Rating API

一个生产就绪的电影评分 API，使用 Spring Boot、Docker 和 CI/CD 构建。

## 项目概述

这是一个完整的 RESTful API，用于管理电影和评分。项目包含：

- **Spring Boot 3.2** - Java Web 框架
- **PostgreSQL** - 生产数据库
- **H2** - 测试数据库
- **Docker & Docker Compose** - 容器化部署
- **Gitea Actions** - CI/CD 自动化管道
- **JUnit 5** - 单元测试和集成测试

## 功能特性

- 电影管理（CRUD 操作）
- 电影评分系统（1-10 分）
- RESTful API 端点
- 数据验证和异常处理
- 完整的测试覆盖

### Bonus 功能

- ✅ **Swagger/OpenAPI 文档** - 自动生成的 API 文档，访问 `/swagger-ui.html`
- ✅ **JaCoCo 测试覆盖率报告** - CI/CD 管道中自动生成测试覆盖率报告
- ✅ **Flyway 数据库迁移** - 版本控制的数据库迁移脚本

## 项目结构

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/
│   │   │   ├── controller/     # REST 控制器
│   │   │   ├── service/         # 业务逻辑层
│   │   │   ├── repository/      # 数据访问层
│   │   │   ├── entity/          # JPA 实体
│   │   │   ├── exception/       # 自定义异常
│   │   │   └── config/          # 配置类（OpenAPI等）
│   │   └── resources/
│   │       ├── application.properties          # 开发配置（H2）
│   │       ├── application-prod.properties     # 生产配置（PostgreSQL）
│   │       └── db/migration/                  # Flyway 数据库迁移脚本
│   └── test/
│       └── java/com/movies/
│           ├── service/         # 服务层测试
│           └── controller/     # 控制器集成测试
├── Dockerfile                   # Docker 镜像构建文件
├── docker-compose.yml           # Docker Compose 配置
├── pom.xml                      # Maven 配置
└── README.md                    # 项目文档
```

## 快速开始

### 前置要求

- Java 17 或更高版本
- Maven 3.6+
- Docker 和 Docker Compose
- PostgreSQL（如果本地运行）

### 本地开发

1. **克隆仓库**
   ```bash
   git clone <repository-url>
   cd lab12_-gitea
   cd movie-api
   ```

2. **运行测试**
   ```bash
   mvn test
   ```

3. **启动应用（使用 H2 内存数据库）**
   ```bash
   mvn spring-boot:run
   ```

   应用将在 `http://localhost:8080` 启动

### 使用 Docker Compose 运行

1. **配置环境变量**
   ```bash
   # 复制示例文件
   cp .env.example .env
   
   # 编辑 .env 文件，设置数据库凭据
   # DB_USER=your_username
   # DB_PASSWORD=your_password
   ```

2. **启动服务**
   ```bash
   docker compose up --build
   ```

   这将启动：
   - PostgreSQL 数据库（端口 5432）
   - Movie API 应用（端口 8080）

3. **验证运行**
   ```bash
   # 检查 API 健康状态
   curl http://localhost:8080/api/movies
   ```

4. **停止服务**
   ```bash
   docker compose down
   ```

   **注意**：数据会持久化在 Docker volume 中，使用 `docker compose down -v` 可以删除数据。

## API 端点

### 电影管理

- `GET /api/movies` - 获取所有电影
- `GET /api/movies/{id}` - 获取指定电影
- `POST /api/movies` - 创建新电影
- `PUT /api/movies/{id}` - 更新电影
- `DELETE /api/movies/{id}` - 删除电影

### 评分管理

- `GET /api/movies/{id}/ratings` - 获取电影的所有评分
- `POST /api/movies/{id}/ratings` - 为电影添加评分

### 示例请求

**创建电影：**
```bash
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{
    "title": "The Matrix",
    "director": "Wachowski Brothers",
    "releaseDate": "1999-03-31",
    "duration": 136
  }'
```

**添加评分：**
```bash
curl -X POST http://localhost:8080/api/movies/1/ratings \
  -H "Content-Type: application/json" \
  -d '{
    "score": 9,
    "comment": "Amazing movie!"
  }'
```

## 测试

### 运行所有测试
```bash
mvn test
```

### 测试覆盖

项目包含以下测试：

- **MovieServiceTest** - 电影服务单元测试（7 个测试）
- **RatingServiceTest** - 评分服务单元测试（6 个测试）
- **MovieControllerTest** - 控制器集成测试（6 个测试）

测试使用 H2 内存数据库，确保测试独立且快速。

### 生成测试覆盖率报告（Bonus）

```bash
mvn test jacoco:report
```

报告将生成在 `target/site/jacoco/index.html`，可以在浏览器中打开查看详细的覆盖率信息。

## CI/CD 管道

项目包含 Gitea Actions 工作流，位于 `.gitea/workflows/` 目录。

### 管道阶段

1. **Build** - 编译项目
   - 使用 Maven 编译源代码
   - 跳过测试以加快构建速度

2. **Test** - 运行测试
   - 执行所有 JUnit 测试
   - 生成 JaCoCo 测试覆盖率报告（Bonus）
   - 如果测试失败，管道会停止

3. **Package** - 打包应用
   - 构建 JAR 文件
   - 构建 Docker 镜像
   - 使用提交 SHA 标记镜像

### 配置工作流

1. 将 `.gitea/workflows/example-student-id.yaml` 复制为你的学号：
   ```bash
   cp .gitea/workflows/example-student-id.yaml .gitea/workflows/2023000000.yaml
   ```
   （将 `2023000000` 替换为你的实际学号）

2. 推送到你的 Gitea 服务器以触发管道

3. 在 Gitea 界面中查看管道运行状态

## Bonus 功能说明

### Swagger/OpenAPI 文档

项目集成了 Swagger/OpenAPI 3.0，提供交互式 API 文档。

**访问方式：**
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs

**功能：**
- 查看所有 API 端点
- 测试 API 请求
- 查看请求/响应模型
- 自动生成的 API 文档

### JaCoCo 测试覆盖率报告

在 CI/CD 管道中自动生成测试覆盖率报告。

**本地生成：**
```bash
mvn test jacoco:report
```

**查看报告：**
打开 `target/site/jacoco/index.html` 查看详细的覆盖率信息，包括：
- 类覆盖率
- 方法覆盖率
- 行覆盖率
- 分支覆盖率

### Flyway 数据库迁移

使用 Flyway 进行版本控制的数据库迁移。

**迁移脚本位置：**
- `src/main/resources/db/migration/`

**迁移脚本：**
- `V1__Create_movies_table.sql` - 创建电影表
- `V2__Create_ratings_table.sql` - 创建评分表

**工作原理：**
- 应用启动时自动执行未应用的迁移脚本
- 迁移脚本按版本号顺序执行
- 已执行的迁移会被记录，不会重复执行

## 配置说明

### 开发环境（application.properties）
- 使用 H2 内存数据库
- 启用 SQL 日志
- 启用 H2 控制台（`/h2-console`）

### 生产环境（application-prod.properties）
- 使用 PostgreSQL
- 从环境变量读取数据库配置
- 禁用 SQL 日志以提高性能

### 环境变量

| 变量名 | 描述 | 默认值 |
|--------|------|--------|
| `DB_HOST` | 数据库主机 | `localhost` |
| `DB_PORT` | 数据库端口 | `5432` |
| `DB_NAME` | 数据库名称 | `moviedb` |
| `DB_USER` | 数据库用户名 | `postgres` |
| `DB_PASSWORD` | 数据库密码 | `postgres` |

## 技术决策

### 为什么使用多阶段 Docker 构建？
- 减小最终镜像大小（只包含运行时依赖）
- 提高构建缓存效率
- 分离构建和运行环境

### 为什么测试使用 H2 而生产使用 PostgreSQL？
- H2 是内存数据库，测试速度快
- 测试不需要持久化数据
- 生产环境需要数据持久化和更好的性能

### 为什么使用环境变量而不是硬编码？
- 安全性：不将敏感信息提交到代码库
- 灵活性：不同环境可以使用不同配置
- 最佳实践：符合 12-Factor App 原则

## 故障排除

### Docker Compose 启动失败
- 检查端口 8080 和 5432 是否被占用
- 确认 Docker 和 Docker Compose 已正确安装
- 查看容器日志：`docker compose logs`

### 数据库连接失败
- 确认 `.env` 文件中的数据库凭据正确
- 检查数据库容器是否健康：`docker compose ps`
- 查看应用日志：`docker compose logs app`

### 测试失败
- 确保 Java 17 已安装
- 运行 `mvn clean test` 清理并重新测试
- 检查测试日志中的具体错误信息

## 开发流程建议

### Git 工作流

1. **创建功能分支**
   ```bash
   git checkout -b feature/add-new-endpoint
   ```

2. **进行更改并提交**
   ```bash
   git add .
   git commit -m "Add new endpoint for movie search"
   ```

3. **运行测试确保通过**
   ```bash
   mvn test
   ```

4. **推送到远程**
   ```bash
   git push origin feature/add-new-endpoint
   ```

5. **创建 Pull Request**

### 提交消息规范

使用清晰的提交消息：
- ✅ `Add JUnit tests for MovieService`
- ✅ `Configure PostgreSQL connection in docker-compose`
- ✅ `Fix rating validation to reject negative values`
- ❌ `fix` 或 `update` 或 `asdfgh`

## 许可证

本项目用于教育目的。

## 作者

[你的名字]

## 更新日志

- **v1.0.0** - 初始版本
  - 电影和评分 CRUD 操作
  - Docker Compose 配置
  - CI/CD 管道
  - 完整的测试覆盖

