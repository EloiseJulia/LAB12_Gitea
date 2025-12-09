# Movie API

## Run tests (no Docker)
```bash
./mvnw test
```
Windows 可用 `mvnw.cmd test`。

## 启动应用（带 PostgreSQL，Docker Compose）
```bash
cp .env.example .env   # 首次准备环境变量
docker compose up --build
```
应用默认在 http://localhost:8080，数据保存在卷 `db-data`。

## 配置文件
- 开发环境：`src/main/resources/application.properties`（H2 内存库）。
- 生产配置：`src/main/resources/application-prod.properties`，从环境变量 `DB_HOST/DB_PORT/DB_NAME/DB_USER/DB_PASSWORD` 读取。

## CI 流程
- 触发：push 到 `2023903116` 分支。
- 阶段：Build (`./mvnw compile`) → Test (`./mvnw test`) → Package (`./mvnw package -DskipTests` + `docker build`) → Compose 验证（`docker compose up -d --build` 然后 down）。

## 注意
- `.env` 不提交，模板参考 `.env.example`。
- 本地如未安装 Docker，可直接用 `./mvnw spring-boot:run`（使用 H2）。
