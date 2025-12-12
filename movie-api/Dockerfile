# syntax=docker/dockerfile:1

############################################
# Stage 1: Build the JAR using Maven inside Docker
############################################
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Copy only the Maven descriptor first to leverage Docker layer caching
COPY pom.xml ./

# Download dependencies (faster subsequent builds)
RUN mvn -q -DskipTests dependency:go-offline

# Copy application source code
COPY src ./src

# Build the application JAR
RUN mvn -q -DskipTests package


############################################
# Stage 2: Run the application with a JRE
############################################
FROM eclipse-temurin:21-jre
WORKDIR /app

# Create a non-root user for running the application
RUN useradd -m -u 10001 appuser

# Copy the built JAR from the build stage
COPY --from=build /workspace/target/*.jar /app/app.jar

# Change ownership to non-root user
RUN chown -R appuser:appuser /app

# Switch to non-root user
USER appuser

# Expose the application port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]


