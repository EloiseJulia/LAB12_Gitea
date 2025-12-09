# ================================
# Stage 1: Build
# ================================
FROM maven:3.9.0-eclipse-temurin-21 AS build
WORKDIR /app

# 只先复制 pom.xml，用于下载依赖缓存，加快构建
COPY pom.xml .
RUN mvn dependency:go-offline

# 复制源码
COPY src ./src

# 打包应用（跳过测试）
RUN mvn clean package -DskipTests

# ================================
# Stage 2: Run
# ================================
FROM eclipse-temurin:21
WORKDIR /app

# 拷贝 jar 文件（使用通配符，自动匹配版本号）
COPY --from=build /app/target/*.jar app.jar

# 暴露端口
EXPOSE 8080

# 启动应用
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
