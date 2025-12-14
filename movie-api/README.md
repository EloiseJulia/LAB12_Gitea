# Movie Rating API (J09)

Spring Boot implementation of the J09 Movie Rating API practice with Docker & CI ready structure.

## 本地运行
```bash
cd movie-api
mvn spring-boot:run
```
H2 控制台：`/h2-console`（JDBC URL: `jdbc:h2:mem:moviedb`）。

## 测试
```bash
mvn test
```
覆盖 service 单测与 controller 集成测。

## Docker
1. 复制 `.env.example` 为 `.env`，填入 DB_USER/DB_PASSWORD 等值。  
2. 构建并启动：
```bash
docker compose up --build
```
应用使用 `SPRING_PROFILES_ACTIVE=prod` 连接 Postgres。

## CI/CD
- 提供 `.gitea/workflows/student-id.yaml`（请将文件名改为你的学号）  
- 阶段：Build（mvn clean compile）→ Test（mvn test）→ Package（docker build）

## 主要端点
- `GET /api/movies` — 列出电影及平均分
- `GET /api/movies/{id}` — 电影详情
- `GET /api/movies/{id}/average` — 平均分
- `POST /api/ratings` — 新增评分（JSON: movieId, userName, stars 1-5, comment 可选）
- `GET /api/ratings/movie/{movieId}` — 查看电影评分

## 其他说明
- 预置电影：Amelie、Inception、The Godfather（`CommandLineRunner`）
- 校验与业务异常以统一 `ErrorResponse` 返回
