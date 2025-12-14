
FROM docker.1panel.live/library/maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app


COPY pom.xml .


COPY src ./src
RUN mvn clean package -DskipTests


FROM docker.1panel.live/library/eclipse-temurin:21-jdk-alpine

WORKDIR /app


COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]