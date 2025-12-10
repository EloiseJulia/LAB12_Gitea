# Build stage
FROM maven:3.9.9-eclipse-temurin-21 AS build  

COPY .m2/settings.xml /root/.m2/settings.xml
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Run stage 
FROM eclipse-temurin:21-jre
COPY --from=build target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar", "--spring.profiles.active=prod"]