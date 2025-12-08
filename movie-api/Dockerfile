# ---- 依赖缓存层 ----
FROM eclipse-temurin:17-jdk-jammy AS cache
WORKDIR /app
COPY pom.xml mvnw ./
COPY .mvn .mvn
RUN --mount=type=cache,target=/root/.m2 ./mvnw dependency:go-offline -B

# ---- 编译 ----
FROM cache AS build
WORKDIR /app
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 ./mvnw clean package -DskipTests -B

# ---- 运行 ----
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# 创建非 root 用户
RUN groupadd -r app && useradd -r -g app app
USER app:app

ARG JAR_FILE=/app/target/*.jar
COPY --from=build ${JAR_FILE} app.jar

EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]