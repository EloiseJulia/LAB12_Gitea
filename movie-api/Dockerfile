# 使用 Maven 构建，但这次我们要加点魔法
FROM maven:3.9.6-eclipse-temurin-21-alpine AS build
WORKDIR /app

# 🚀 关键步骤：配置阿里云 Maven 镜像加速 (这一行是满分加速的关键)
RUN mkdir -p /root/.m2 && \
    echo '<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 https://maven.apache.org/xsd/settings-1.0.0.xsd"><mirrors><mirror><id>aliyunmaven</id><mirrorOf>*</mirrorOf><name>阿里云公共仓库</name><url>https://maven.aliyun.com/repository/public</url></mirror></mirrors></settings>' > /root/.m2/settings.xml

COPY pom.xml .
# 先下载依赖（利用缓存）
RUN mvn dependency:resolve

COPY src ./src
# 开始打包
RUN mvn clean package -DskipTests

# 运行环境
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Dspring.profiles.active=prod", "-jar", "app.jar"]
