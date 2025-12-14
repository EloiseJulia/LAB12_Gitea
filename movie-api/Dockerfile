# =================================================================
# Stage 1: Build the application
# =================================================================
FROM eclipse-temurin:21-jdk-jammy AS build

# Set the working directory
WORKDIR /app

# -------------------- CRITICAL FIX --------------------
# Copy the Maven wrapper scripts and configuration first
# This ensures the './mvnw clean install' command can be executed
COPY mvnw .
COPY .mvn ./.mvn
# ------------------------------------------------------

# Copy the pom.xml and source code
COPY pom.xml .
COPY src ./src

# Build the project, skipping tests as they should be run on the host or a separate CI stage
RUN ./mvnw clean install -DskipTests

# =================================================================
# Stage 2: Create the final, minimal image
# =================================================================
FROM eclipse-temurin:21-jre-jammy AS final

# Set the working directory
WORKDIR /app

# Copy the built JAR from the build stage. Assumes the JAR name is derived from pom.xml.
# We explicitly rename it to movie-api.jar for simplicity.
COPY --from=build /app/target/*.jar movie-api.jar

# Expose the port the Spring Boot application runs on
EXPOSE 8080

# The command to run the application, activating the 'prod' profile
# The 'prod' profile will load application-prod.properties, which uses ENV variables (DB_HOST, etc.).
ENTRYPOINT ["java", "-Dspring.profiles.active=prod", "-jar", "movie-api.jar"]