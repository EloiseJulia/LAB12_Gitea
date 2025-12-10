# 多阶段构建
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# 复制 Maven 配置文件
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源代码
COPY src ./src
RUN mvn clean package -DskipTests

# 运行阶段
FROM eclipse-temurin:21-jre
WORKDIR /app

# 复制 jar 文件
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
