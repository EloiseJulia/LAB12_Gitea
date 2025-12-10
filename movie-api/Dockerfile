# ---------------- 阶段1：构建 ----------------
FROM maven:3.8.4-openjdk-17-slim AS build
WORKDIR /app

# 阿里云镜像
RUN mkdir -p /usr/share/maven/ref && \
  echo '<?xml version="1.0" encoding="UTF-8"?>\n\
<settings>\n\
  <mirrors>\n\
    <mirror>\n\
      <id>aliyun</id>\n\
      <mirrorOf>*</mirrorOf>\n\
      <name>阿里云公共仓库</name>\n\
      <url>https://maven.aliyun.com/repository/public</url>\n\
    </mirror>\n\
  </mirrors>\n\
</settings>' > /usr/share/maven/ref/settings-docker.xml
ENV MAVEN_CONFIG="/usr/share/maven/ref/settings-docker.xml"

COPY pom.xml .
RUN mvn -s $MAVEN_CONFIG dependency:go-offline -B
COPY src ./src
RUN mvn -s $MAVEN_CONFIG clean package -DskipTests

# ---------------- 阶段2：运行 ----------------
FROM openjdk:17-jdk-slim
WORKDIR /app

# curl 用于健康检查
COPY --from=build /usr/bin/curl /usr/local/bin/curl
RUN chmod +x /usr/local/bin/curl

# 复制 jar
COPY --from=build /app/target/*.jar app.jar

# 非 root 用户
RUN groupadd -r spring && useradd -r -g spring spring
RUN mkdir -p /app/config /app/logs
USER spring:spring

# 日志 & 配置外挂点
VOLUME ["/app/logs", "/app/config"]
EXPOSE 8080

ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:MaxMetaspaceSize=256m -XX:+UseG1GC -XX:+UseStringDeduplication -Djava.security.egd=file:/dev/./urandom -Dspring.profiles.active=prod"

# 健康检查（HTTP）
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# 启动命令：不再强制加载外挂配置
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]