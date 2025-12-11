# ====== 1. Build Stage: construct JAR ======
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

COPY mvnw .
COPY .mvn/ .mvn/
RUN chmod +x ./mvnw || true
RUN ./mvnw -B -DskipTests package || mvn -B -DskipTests package

# ====== 2. Runtime Stage: run JAR ======
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/movies-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
