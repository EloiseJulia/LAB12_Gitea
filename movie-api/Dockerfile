# 使用 1panel 镜像源 (学校服务器应该能连上)
FROM docker.1panel.live/library/maven:3.8.5-openjdk-17 AS build
WORKDIR /app

# 复制配置
COPY pom.xml .

# 保留阿里云加速 (为了编译快)
RUN mkdir -p /root/.m2 && \
    echo '<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 https://maven.apache.org/xsd/settings-1.0.0.xsd"><mirrors><mirror><id>aliyunmaven</id><mirrorOf>*</mirrorOf><name>Aliyun Public</name><url>https://maven.aliyun.com/repository/public</url></mirror></mirrors></settings>' > /root/.m2/settings.xml

# 复制源码并编译
COPY src ./src
RUN mvn clean package -DskipTests

# 运行时镜像
FROM docker.1panel.live/library/openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
