# --- 第一阶段：编译构建 ---
# 使用国内镜像源的 Maven
FROM docker.1panel.live/library/maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

# 1. 下载依赖
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 2. 打包代码
COPY src ./src
RUN mvn clean package -DskipTests

# --- 第二阶段：运行环境 ---
# 使用国内镜像源的 Java
FROM docker.1panel.live/library/eclipse-temurin:21-jdk-alpine

WORKDIR /app

# 复制构建好的 jar 包
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]