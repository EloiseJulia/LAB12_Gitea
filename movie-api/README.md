# Movie Rating API

## 如何运行测试
\\\ash
mvn test
\\\

## 如何启动应用
\\\ash
docker compose up --build
\\\
访问 http://localhost:8080/movies

## CI/CD 流水线说明
- **build**：mvn compile -DskipTests
- **test**：mvn test
- **package**：docker build -t movie-api:latest .

## 环境变量
复制 .env.example 为 .env 并填写真实值。
