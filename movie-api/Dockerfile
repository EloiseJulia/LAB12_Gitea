FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app
COPY target/movie-api-1.0.0.jar app.jar

# BONUS: Run as non-root user for security 
RUN addgroup -g 1001 appgroup && adduser -S -u 1001 appuser -G appgroup
USER 1001

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]