# -------------------------
# Stage 1: Build the application
# -------------------------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom.xml first to cache dependencies
COPY pom.xml .

# === 优化：添加阿里云 Maven 镜像以加速下载 ===
# 这一步会覆盖 Maven 默认的 settings.xml，配置阿里云作为镜像源
RUN echo '<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0" \
  xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" \
  xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 \
                      https://maven.apache.org/xsd/settings-1.0.0.xsd"> \
  <mirrors> \
    <mirror> \
      <id>aliyunmaven</id> \
      <mirrorOf>*</mirrorOf> \
      <name>阿里云公共仓库</name> \
      <url>https://maven.aliyun.com/repository/public</url> \
    </mirror> \
  </mirrors> \
</settings>' > /usr/share/maven/conf/settings.xml
# ==========================================

# 预下载依赖 (利用 Docker 缓存)
# 如果 pom.xml 没变，这一步以后会被缓存，大大加快构建速度
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application (跳过测试，因为测试在 CI 流水线里跑)
RUN mvn clean package -DskipTests

# -------------------------
# Stage 2: Run the application
# -------------------------
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# 从构建阶段复制生成的 jar 包
COPY --from=build /app/target/*.jar app.jar

# 暴露端口
EXPOSE 8080

# 启动命令，激活 prod 配置文件
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=prod", "app.jar"]