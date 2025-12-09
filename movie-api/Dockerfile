# Stage 1: Build Stage - Responsible for compiling and packaging JAR
FROM maven:3.9-eclipse-temurin-17-alpine AS build

# Copy all files from current directory to container's /app directory
WORKDIR /app
COPY . .

# Use Maven commands to clean, compile, run tests, and package JAR
RUN mvn clean package -DskipTests

# Stage 2: Run Stage - Responsible for running JAR
FROM eclipse-temurin:17-jre-alpine

# Set working directory
WORKDIR /app

# Copy the generated JAR file from build stage
COPY --from=build /app/target/*.jar app.jar

# Expose Spring Boot default port
EXPOSE 8080

# Container startup command: run JAR file
CMD ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]