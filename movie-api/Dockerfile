# 使用官方Maven镜像作为构建阶段
# FROM maven:3.8.4-openjdk-21 AS builder
FROM maven:3.8.4 AS builder
# 设置工作目录
WORKDIR /app

# 复制pom.xml和源代码
COPY pom.xml .
COPY src ./src

# 构建应用
RUN mvn clean package -DskipTests

# 使用OpenJDK运行时镜像
# FROM openjdk:21-jdk-slim
FROM openjdk:25-ea-21-jdk-slim

# 设置工作目录
WORKDIR /app

# 从构建阶段复制jar文件
COPY --from=builder /app/target/*.jar app.jar

# 暴露端口
EXPOSE 8080

# 运行应用d
ENTRYPOINT ["java", "-jar", "app.jar"]
