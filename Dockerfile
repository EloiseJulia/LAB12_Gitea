# Build Stage (编译阶段)
FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# 跳过测试进行打包，因为我们在 CI 阶段会跑测试
RUN mvn clean package -DskipTests

# Run Stage (运行阶段)
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# 启动时激活 prod 配置文件
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=prod", "app.jar"]
