# -------- Build stage --------
FROM openjdk:21-jdk-slim AS build

WORKDIR /app

RUN apt-get update && \
    apt-get install -y maven && \
    rm -rf /var/lib/apt/lists/*

COPY pom.xml .


COPY src ./src
RUN mvn package -DskipTests

# -------- Runtime stage --------
FROM openjdk:21-jdk-slim

WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]