# Use official Maven image as build stage
# FROM maven:3.8.4-openjdk-21 AS builder
FROM maven:3.8.4 AS builder
# Set working directory
WORKDIR /app

# Copy pom.xml and source code
COPY pom.xml .
COPY src ./src

# Build application
RUN mvn clean package -DskipTests

# Use OpenJDK runtime image
# FROM openjdk:21-jdk-slim
FROM openjdk:25-ea-21-jdk-slim

# Set working directory
WORKDIR /app

# Copy jar file from build stage
COPY --from=builder /app/target/*.jar app.jar

# Expose port
EXPOSE 8080

# Run application
ENTRYPOINT ["java", "-jar", "app.jar"]
