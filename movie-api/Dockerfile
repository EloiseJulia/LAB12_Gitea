
FROM maven:3.9.3-eclipse-temurin-17 AS build


WORKDIR /app


COPY pom.xml .
COPY src ./src


RUN mvn clean package -DskipTests


FROM eclipse-temurin:17-jre-jammy


RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*


RUN groupadd -r appuser && useradd -r -g appuser appuser


WORKDIR /app


COPY --from=build /app/target/*.jar app.jar


RUN chown appuser:appuser app.jar


USER appuser


EXPOSE 8080


HEALTHCHECK --interval=30s --timeout=3s --start-period=30s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1


ENTRYPOINT ["java", "-jar", "app.jar"]