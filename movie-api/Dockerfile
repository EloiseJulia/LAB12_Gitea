FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/movie_project-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]