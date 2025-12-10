package com.example.Movie.config;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Movie Rating API",
        version = "1.0.0",
        description = """
            ## 📚 Movie Rating API Documentation
            
            A comprehensive REST API for managing movies and ratings with JWT authentication.
            
            ### 🔐 Authentication
            1. Register at `/api/auth/register`
            2. Login at `/api/auth/login` to get JWT token
            3. Use token in Authorization header: `Bearer <token>`
            
            ### 📊 Rate Limits
            - Public: 100 requests/hour
            - Authenticated: 1000 requests/hour
            - Admin: 5000 requests/hour
            
            ### 📍 Endpoints
            - `/api/movies` - Movie management
            - `/api/ratings` - Rating management
            - `/api/auth` - Authentication
            - `/api/admin` - Admin operations
            
            ### 🔧 Technologies
            - Java 17 + Spring Boot 3.1
            - PostgreSQL + Flyway
            - JWT + Spring Security
            - Docker + Docker Compose
            """,
        contact = @Contact(
            name = "Movie API Team",
            email = "support@movieapi.com",
            url = "https://movieapi.com"
        ),
        license = @License(
            name = "MIT License",
            url = "https://opensource.org/licenses/MIT"
        ),
        termsOfService = "https://movieapi.com/terms"
    ),
    servers = {
        @Server(
            url = "http://localhost:8080",
            description = "Development Server"
        ),
        @Server(
            url = "https://api.movieapi.com",
            description = "Production Server"
        )
    },
    security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = "Enter JWT token"
)
public class OpenApiConfig {
}