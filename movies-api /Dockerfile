# Build stage (构建阶段)
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# 跳过测试打包，加快速度
RUN mvn clean package -DskipTests

# Run stage (运行阶段)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# 使用 prod 配置启动
ENTRYPOINT ["java", "-Dspring.profiles.active=prod", "-jar", "app.jar"]