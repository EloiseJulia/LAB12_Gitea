# ================================
# Stage 1: Build
# ================================
FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

# 只先拷贝 pom.xml，加快依赖缓存
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 拷贝源代码
COPY src ./src

# 构建 jar 包，跳过测试
RUN mvn clean package -DskipTests

# ================================
# Stage 2: Run
# ================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# 拷贝构建好的 jar
COPY --from=build /app/target/movie-api-0.0.1-SNAPSHOT.jar app.jar

# 运行命令，使用 prod profile
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=prod", "app.jar"]
