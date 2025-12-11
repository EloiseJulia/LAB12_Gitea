# 多阶段构建：第一阶段编译项目
FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# 编译并打包（跳过测试以加快构建）
RUN mvn package -DskipTests

# 第二阶段运行应用 - 使用已有的maven镜像代替openjdk
FROM maven:3.8.5-openjdk-17
WORKDIR /app
# 从构建阶段复制打包好的JAR文件
COPY --from=build /app/target/*.jar app.jar
# 暴露端口
EXPOSE 8080
# 启动命令（使用生产环境配置）
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]
