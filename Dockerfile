# Build stage
FROM maven:3.9.4-eclipse-temurin-21 AS builder

WORKDIR /build

COPY movie_api/ .

RUN mvn -B clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /build/target/movie_project-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENV JAVA_OPTS="-Xms128m -Xmx512m"

# Install curl for health check
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD curl -f http://localhost:8080/api/movies || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]