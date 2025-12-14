# Movie Rating API - Final Exam Submission

这是一个用于电影评分的 RESTful API，已按照生产环境标准进行了容器化（Docker）和自动化部署（Gitea Actions）。

## 📋 1. 项目配置 (Configuration)

本项目遵循 **Secrets Management** 安全规范，不在代码中硬编码敏感信息。

在运行项目之前，请确保配置了环境变量：

1. 复制示例配置文件：

   ```
   cp .env.example .env
   ```

2. （可选）如果需要，可以在 `.env` 中修改数据库密码，默认配置如下：

   - `DB_HOST=mysqldb`
   - `DB_USER=root`
   - `DB_PASSWORD=password`
   - `DB_NAME=moviedb`

## 🚀 2. 如何启动应用 (Docker)

本项目使用 Docker Compose 编排了 **Java Spring Boot 应用** 和 **MySQL 8.0 数据库**。

### 启动步骤

在 `movie-api` 目录下运行：

```
docker compose up --build
```

### 验证运行

- **API 地址**: `http://localhost:8080`
- **数据库端口**: `3306` (容器内)
- **健康检查**: 容器配置了 `healthcheck`，确保应用在数据库准备好之后才会完全启动。

如果要停止并清理容器：

```
docker compose down
```

## 🧪 3. 如何运行测试 (Local Testing)

本项目包含 JUnit 5 单元测试和集成测试。测试环境使用 **H2 内存数据库**，确保测试独立于外部 MySQL 服务。

在本地运行所有测试：

```
mvn test
```

## ⛓️ 4. CI/CD 流水线说明

本项目配置了 Gitea Actions 自动化流水线，配置文件位于 `.gitea/workflows/<student_id>.yaml`。

流水线包含以下三个阶段，会在每次 `push` 代码时自动触发：

1. **Build (构建)**
   - 使用 Maven 编译 Java 源代码。
   - 验证代码是否存在语法错误。
2. **Test (测试)**
   - 运行 `mvn test`。
   - 执行所有单元测试和集成测试。
   - **如果测试失败，流水线将自动停止**，阻止构建继续。
3. **Package (打包)**
   - 执行 `docker build` 命令。
   - 验证 `Dockerfile` 是否正确，确保应用可以成功构建为 Docker 镜像。

## 💡 5. 假设与设计决策 (Assumptions & Decisions)

1. **数据库分离策略**：
   - **开发/生产环境**：使用 MySQL 8.0，以模拟真实的生产环境数据持久化需求。
   - **测试环境**：使用 H2 内存数据库（Scope 为 `test`），确保 CI 流水线在没有任何外部依赖的情况下也能快速运行。
2. **安全性设计**：
   - 决定使用 `.env` 文件注入环境变量，而不是在 `docker-compose.yml` 中写死密码。这是为了防止敏感信息泄露到版本控制系统中（符合 "Production Ready" 要求）。
3. **端口映射**：
   - API 暴露在宿主机 `8080` 端口。
   - MySQL 暴露在宿主机 `3306` 端口（如果宿主机已有 MySQL 占用，可在 `.env` 或 `docker-compose.yml` 中修改映射，例如 `3307:3306`）。