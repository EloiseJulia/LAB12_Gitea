# 阶段 1: 构建阶段 (使用 Maven 官方镜像)
FROM maven:3.9.5-eclipse-temurin-17-alpine AS build

# 设置工作目录
WORKDIR /app

# 复制 Maven 项目文件
COPY pom.xml .
COPY src ./src

# 执行 Maven 打包操作，跳过测试 (测试已在 CI 流程中执行过)
# -Dmaven.test.skip=true 
RUN mvn clean package -DskipTests

# 阶段 2: 运行阶段 (使用轻量级的 JRE 镜像)
# 使用 temurin:17-jre-alpine 是标准的生产环境优化
FROM eclipse-temurin:17-jre-alpine

# 将应用 JAR 包添加到容器中
# 从构建阶段复制生成的 JAR 文件
COPY --from=build /app/target/*.jar app.jar

# 暴露 Spring Boot 默认端口
EXPOSE 8080

# 设置容器启动命令
# 启动 Spring Boot 应用
ENTRYPOINT ["java", "-jar", "app.jar"]