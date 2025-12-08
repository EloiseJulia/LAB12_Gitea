# syntax=docker/dockerfile:1.4

# Standard multi-stage Dockerfile
# Build with Maven (uses official maven image with JDK21)
FROM maven:3.9.11-eclipse-temurin-21-alpine AS build
WORKDIR /workspace

# Copy pom first to cache dependencies
COPY pom.xml ./

# Download dependencies to leverage layer caching
RUN mvn -B -DskipTests dependency:go-offline

# Copy source and build application
COPY src ./src
RUN mvn -B -DskipTests package

# Runtime image with JDK21 (lightweight JRE)
FROM eclipse-temurin:21-jre-jammy AS runtime
WORKDIR /app

# Copy final jar from build stage
COPY --from=build /workspace/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]