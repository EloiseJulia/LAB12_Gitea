# Movie Rating API - Final Exam Submission

这是一个基于 Spring Boot 构建的生产级电影评分 REST API。本项目已按照系统管理与 DevOps 的最佳实践进行了容器化（Docker）、自动化测试覆盖以及 CI/CD 流水线配置。

Author: Student ID 2023903989

## ✅ 核心功能实现 (Features Implemented)

本项目已完全实现考试指导文档中的所有要求：

1. **容器化部署 (Docker Compose)**:
   - 实现了 Java 应用与 MySQL 8.0 数据库的容器化编排。
   - 使用 Docker Volume 实现数据库持久化。
   - 配置了 Healthcheck 机制，确保服务启动顺序正确。
2. **安全配置 (Secrets Management)**:
   - 严格遵循安全规范，使用 `.env` 文件注入敏感环境变量（如数据库密码）。
   - 提供了 `.env.example` 模板用于开发协作。
3. **CI/CD 流水线 (Gitea Actions)**:
   - 配置了完整的自动化工作流：`Build` -> `Test` -> `Package`。
   - 每次代码提交（Push）自动触发，确保构建质量。
4. **自动化测试 (JUnit 5)**:
   - 包含 Service 层单元测试和 Controller 层集成测试。
   - 测试环境使用 H2 内存数据库，与生产环境隔离。
5. **🎁 Bonus: API 文档 (Swagger/OpenAPI)**:
   - 集成了 Swagger UI，提供可视化的 API 调试界面。

## ⚙️ 1. 项目配置 (Configuration)

本项目依赖环境变量来管理敏感信息。在启动前，请确保项目根目录下存在 `.env` 文件。

**快速设置：**

```
# 从模板复制配置文件
cp .env.example .env
```

默认配置如下（可在 `.env` 中修改）：

- `DB_HOST=mysqldb` (Docker Service Name)
- `DB_PORT=3306`
- `DB_NAME=moviedb`
- `DB_USER=root`

## 🚀 2. 启动应用 (Running the App)

### 使用 Docker (推荐)

这是生产环境的运行方式，一键启动所有服务。

```
# 构建镜像并启动服务
docker compose up -d --build

# 查看运行日志
docker compose logs -f
```

- **API 访问地址**: `http://localhost:8080`
- **Swagger 文档**: `http://localhost:8080/swagger-ui/index.html` (Bonus Feature)

### 停止服务

```
docker compose down
```

## 🧪 3. 运行测试 (Testing)

项目包含完整的单元测试套件。测试运行时会自动使用 H2 内存数据库，无需启动 Docker MySQL。

```
# 运行所有测试
mvn test
```

## ⛓️ 4. CI/CD 流水线架构

自动化流水线配置文件位于 `.gitea/workflows/<student_id>.yaml`。

| **阶段 (Stage)** | **描述 (Description)**                                       |
| ---------------- | ------------------------------------------------------------ |
| **Build**        | 编译 Java 源代码，检查语法错误。                             |
| **Test**         | 运行 `mvn test`，执行单元测试与集成测试。任何失败都会终止流水线。 |
| **Package**      | 执行 `docker build`，验证 Docker 镜像能否成功构建。          |

## 💡 5. 设计决策与架构说明

1. **数据库策略 (Database Strategy)**
   - **生产环境 (Production)**: 使用 **MySQL 8.0**。这是为了模拟真实的生产数据持久化需求，利用 MySQL 的强一致性和广泛支持。
   - **测试环境 (Testing)**: 使用 **H2 Database**。利用其内存特性加快测试执行速度，确保持续集成（CI）环境下的零外部依赖。
2. **架构模式 (Architecture Pattern)**
   - 采用了 **DTO (Data Transfer Object)** 模式将内部实体与外部 API 响应解耦，提高了系统的灵活性和安全性。
   - 使用了 **Service Layer** 封装业务逻辑，确保 Controller 层轻量化。
3. **安全管理 (Security)**
   - 移除了 `docker-compose.yml` 中的硬编码密码，转而使用 `env_file` 指令加载环境变量，符合企业级安全标准。



