# syntax=docker/dockerfile:1.4

# Multi-stage build with Java 21 (matches pom)
FROM maven:3.9.11-eclipse-temurin-21-alpine AS build
WORKDIR /workspace

# Copy pom first for dependency caching
COPY movie-api/pom.xml ./pom.xml
RUN mvn -B -DskipTests dependency:go-offline

# Copy source and build
COPY movie-api/src ./src
RUN mvn -B -DskipTests package

# Runtime stage (JRE 21)
FROM eclipse-temurin:21-jre-jammy AS runtime
WORKDIR /app
COPY --from=build /workspace/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
