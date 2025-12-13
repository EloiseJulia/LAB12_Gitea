# Multi-stage Dockerfile for movie_api
FROM maven:3.9.4-eclipse-temurin-21 AS builder

WORKDIR /workspace

# Copy only necessary files for build
COPY mvnw mvnw.cmd ./
COPY .mvn .mvn
COPY pom.xml .
COPY src ./src

RUN chmod +x ./mvnw || true
RUN ./mvnw -B -DskipTests clean package

FROM maven:3.9.4-eclipse-temurin-21

WORKDIR /app

# Copy fat jar produced by Maven
COPY --from=builder /workspace/target/*.jar app.jar

EXPOSE 8080

ENV JAVA_OPTS="-Xms128m -Xmx512m"
ENV SPRING_PROFILES_ACTIVE=prod

HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
