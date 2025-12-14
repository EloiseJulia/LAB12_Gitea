# 1. 基础镜像：使用 Java 17 (与我们开发环境保持一致)
FROM swr.cn-north-4.myhuaweicloud.com/ddn-k8s/docker.io/library/openjdk:17-jdk-slim

# 2. 设置容器内的工作目录
WORKDIR /app

# 3. 将 Maven 构建生成的 jar 包复制到容器中并重命名为 app.jar
# 注意：这假设你已经运行过 mvn package
COPY target/*.jar app.jar

# 4. 暴露应用端口 (Spring Boot 默认是 8080)
EXPOSE 8080

# 5. 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
