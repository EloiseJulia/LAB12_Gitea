# Multi-stage build: compile with Maven wrapper, run on JRE image
FROM mcr.microsoft.com/openjdk/jdk:21-ubuntu AS builder
WORKDIR /app
# Copy Maven wrapper and project files
COPY mvnw ./
COPY .mvn .mvn
COPY pom.xml ./
COPY src ./src
RUN chmod +x mvnw && ./mvnw -B -DskipTests clean package

# Runtime stage (use same JDK image to avoid unavailable runtime tag)
FROM mcr.microsoft.com/openjdk/jdk:21-ubuntu
WORKDIR /app
ENV SPRING_PROFILES_ACTIVE=prod
COPY --from=builder /app/target/movies-0.0.1-SNAPSHOT.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
