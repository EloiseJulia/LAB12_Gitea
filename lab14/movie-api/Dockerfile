FROM maven:3.9-eclipse-temurin-21-alpine

WORKDIR /app

# 下面这些保持不变
RUN addgroup -S spring && adduser -S spring -G spring
USER spring
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
CMD ["--spring.profiles.active=prod"]