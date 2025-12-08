# 多阶段构建：构建阶段
FROM maven:3.8.5-openjdk-11-slim AS build

# 方法1：复制自定义 settings.xml 到用户目录
COPY settings.xml /root/.m2/settings.xml

# 方法2：也可以复制到 Maven 官方推荐目录
COPY settings.xml /usr/share/maven/ref/

# 设置 Maven 配置环境变量
ENV MAVEN_CONFIG=/root/.m2

# 设置工作目录
WORKDIR /workspace

# 技巧1：先只复制 pom.xml 文件
COPY pom.xml .

# 技巧2：提前下载所有依赖（利用 Docker 缓存）
RUN mvn dependency:go-offline -B

# 技巧3：复制源代码
COPY src ./src

# 技巧4：编译打包（跳过测试）
RUN mvn clean package -DskipTests

# 多阶段构建：运行阶段
FROM openjdk:11-jre-slim

# 设置时区（可选）
RUN ln -sf /usr/share/zoneinfo/Asia/Shanghai /etc/localtime

# 设置工作目录
WORKDIR /app

# 从构建阶段复制构建结果
COPY --from=build /workspace/target/*.jar app.jar

# 创建非 root 用户（安全最佳实践）
RUN useradd -m -u 1000 appuser
USER appuser

# 暴露端口
EXPOSE 8080

# 健康检查（可选）
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
