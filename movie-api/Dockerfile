# Multi-stage build for a Spring Boot app
FROM maven:3.9.4-eclipse-temurin-21 as build
WORKDIR /workspace
COPY pom.xml ./
COPY src ./src
# Use Maven (preinstalled) to build the application. Use cache for the local maven repo.
RUN --mount=type=cache,target=/root/.m2 mvn -B -DskipTests package

FROM eclipse-temurin:21-jre-jammy
ARG JAR_FILE=target/demo-0.0.1-SNAPSHOT.jar
# copy the built jar from the build stage
COPY --from=build /workspace/${JAR_FILE} /app/app.jar
EXPOSE 8080
WORKDIR /app
ENTRYPOINT ["java","-jar","/app/app.jar"]
