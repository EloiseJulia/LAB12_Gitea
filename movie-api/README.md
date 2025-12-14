# Movie Rating API

一个生产就绪的电影评分API，使用Spring Boot构建，支持Docker容器化和CI/CD自动化。

## 功能特性

- **电影管理**: 创建、查询、更新和删除电影
- **评分系统**: 为电影添加评分和评论（1-10分）
- **搜索功能**: 按标题或导演搜索电影
- **数据验证**: 完整的输入验证和错误处理
- **RESTful API**: 符合REST规范的API设计

## 技术栈

- **框架**: Spring Boot 3.2.0
- **数据库**: PostgreSQL (生产环境), H2 (开发/测试环境)
- **构建工具**: Maven
- **容器化**: Docker & Docker Compose
- **CI/CD**: Gitea Actions

## 项目结构

```
movie-api/
├── src/
│   ├── main/
│   │   ├── java/com/movies/
│   │   │   ├── controller/      # REST控制器
│   │   │   ├── service/         # 业务逻辑层
│   │   │   ├── repository/      # 数据访问层
│   │   │   ├── model/           # 实体类
│   │   │   └── exception/       # 异常处理
│   │   └── resources/
│   │       ├── application.properties          # 开发配置
│   │       └── application-prod.properties     # 生产配置
│   └── test/
│       └── java/com/movies/
│           ├── service/         # 单元测试
│           └── controller/      # 集成测试
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## 快速开始

### 前置要求

- Java 17+
- Maven 3.6+
- Docker & Docker Compose (用于容器化部署)
- PostgreSQL (可选，用于本地开发)

### 本地开发

1. **克隆仓库**
   ```bash
   git clone <repository-url>
   cd movie-api
   ```

2. **运行测试**
   ```bash
   mvn test
   ```

3. **启动应用（使用H2内存数据库）**
   ```bash
   mvn spring-boot:run
   ```

   应用将在 http://localhost:8080 启动

4. **访问H2控制台**（仅开发环境）
   - URL: http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:testdb`
   - 用户名: `sa`
   - 密码: (留空)

### Docker部署

1. **配置环境变量**
   ```bash
   cp env.example .env
   # 编辑 .env 文件，设置数据库凭据
   ```

2. **构建并启动服务**
   ```bash
   docker compose up --build
   ```

   这将启动：
   - PostgreSQL数据库容器（端口5432）
   - Spring Boot应用容器（端口8080）

3. **验证部署**
   ```bash
   curl http://localhost:8080/api/movies
   ```

4. **停止服务**
   ```bash
   docker compose down
   ```

   **注意**: 使用 `docker compose down -v` 会删除数据库卷，所有数据将丢失。

## API端点

### 电影管理

| 方法 | 端点 | 描述 |
|------|------|------|
| GET | `/api/movies` | 获取所有电影 |
| GET | `/api/movies/{id}` | 根据ID获取电影 |
| POST | `/api/movies` | 创建新电影 |
| PUT | `/api/movies/{id}` | 更新电影 |
| DELETE | `/api/movies/{id}` | 删除电影 |
| GET | `/api/movies/search/title?title={title}` | 按标题搜索 |
| GET | `/api/movies/search/director?director={director}` | 按导演搜索 |

### 评分管理

| 方法 | 端点 | 描述 |
|------|------|------|
| POST | `/api/movies/{movieId}/ratings` | 为电影添加评分 |
| GET | `/api/movies/{movieId}/ratings` | 获取电影的所有评分 |
| GET | `/api/movies/{movieId}/ratings/{ratingId}` | 获取特定评分 |
| PUT | `/api/movies/{movieId}/ratings/{ratingId}` | 更新评分 |
| DELETE | `/api/movies/{movieId}/ratings/{ratingId}` | 删除评分 |

### 请求示例

**创建电影**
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

**添加评分**
```bash
curl -X POST http://localhost:8080/api/movies/1/ratings \
  -H "Content-Type: application/json" \
  -d '{
    "score": 9,
    "comment": "Excellent movie!"
  }'
```

## 测试

### 运行所有测试
```bash
mvn test
```

### 测试覆盖率

项目包含以下测试：

- **MovieService**: 10个单元测试
  - 获取所有电影
  - 根据ID获取电影
  - 创建电影（有效和无效数据）
  - 更新电影
  - 删除电影
  - 搜索功能
  - 异常处理

- **RatingService**: 9个单元测试
  - 创建评分（有效和无效数据）
  - 获取评分
  - 更新评分
  - 删除评分
  - 异常处理

- **MovieController**: 7个集成测试
  - GET/POST/PUT/DELETE操作
  - 数据验证
  - 错误处理

- **RatingController**: 4个集成测试
  - 创建和获取评分
  - 数据验证
  - 错误处理

## CI/CD流水线

项目使用Gitea Actions进行持续集成和持续部署。

### 流水线阶段

1. **构建阶段 (Build)**
   - 检出代码
   - 使用Maven编译项目

2. **测试阶段 (Test)**
   - 运行所有JUnit测试
   - 如果测试失败，流水线停止

3. **打包阶段 (Package)**
   - 构建JAR文件
   - 构建Docker镜像
   - 使用提交SHA标记镜像

### 工作流文件位置

`.gitea/workflows/2023000000.yaml` (使用你的学号作为文件名)

### 触发条件

- 推送到任何分支时自动触发

## 配置说明

### 环境变量

| 变量 | 描述 | 默认值 |
|------|------|--------|
| `DB_HOST` | 数据库主机 | `db` |
| `DB_PORT` | 数据库端口 | `5432` |
| `DB_NAME` | 数据库名称 | `moviedb` |
| `DB_USER` | 数据库用户名 | `postgres` |
| `DB_PASSWORD` | 数据库密码 | `postgres` |
| `SPRING_PROFILES_ACTIVE` | Spring配置文件 | `prod` |

### 配置文件

- `application.properties`: 开发环境配置（使用H2）
- `application-prod.properties`: 生产环境配置（使用PostgreSQL）
- `application.properties` (test): 测试环境配置（使用H2内存数据库）

## 数据库模式

### Movie表
- `id` (Long, Primary Key)
- `title` (String, Not Null)
- `director` (String, Not Null)
- `releaseDate` (LocalDate, Not Null)
- `duration` (Integer, Not Null) - 分钟数

### Rating表
- `id` (Long, Primary Key)
- `movie_id` (Long, Foreign Key)
- `score` (Integer, 1-10, Not Null)
- `comment` (String, Optional)
- `created_at` (LocalDateTime, Not Null)

## 开发决策和假设

1. **数据库选择**
   - 开发/测试: H2内存数据库（快速、无需配置）
   - 生产: PostgreSQL（稳定、功能完整）

2. **多阶段Docker构建**
   - 使用多阶段构建减小最终镜像大小
   - 使用Alpine Linux基础镜像进一步减小体积

3. **安全性**
   - 使用非root用户运行容器
   - 环境变量管理敏感信息
   - `.env`文件已添加到`.gitignore`

4. **测试策略**
   - 单元测试使用Mockito模拟依赖
   - 集成测试使用`@SpringBootTest`和真实数据库
   - 所有测试独立运行，无顺序依赖

5. **错误处理**
   - 全局异常处理器统一处理错误
   - 返回结构化的错误响应
   - 适当的HTTP状态码

## 故障排除

### 常见问题

1. **Docker构建失败**
   - 检查Docker是否运行: `docker ps`
   - 检查Dockerfile语法
   - 查看构建日志: `docker compose build --no-cache`

2. **数据库连接失败**
   - 检查`.env`文件配置
   - 确认PostgreSQL容器健康: `docker compose ps`
   - 查看应用日志: `docker compose logs app`

3. **测试失败**
   - 确保H2依赖在`pom.xml`中
   - 检查测试配置文件
   - 运行单个测试: `mvn test -Dtest=MovieServiceTest`

4. **CI/CD流水线失败**
   - 检查工作流文件语法
   - 确认Gitea服务器可访问
   - 查看流水线日志

## 许可证

本项目仅用于教育目的。

## 作者

学生ID: 2023000000 (请替换为你的学号)

---

**注意**: 这是一个考试项目，展示了生产就绪应用程序的关键特性：测试、容器化和自动化部署。

