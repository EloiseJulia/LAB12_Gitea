package com.movies.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        Contact contact = new Contact()
                .name("Movie API Support")
                .email("support@example.com")
                .url("https://example.com");

        License mitLicense = new License()
                .name("MIT License")
                .url("https://opensource.org/licenses/MIT");

        Info info = new Info()
                .title("Movie Rating API")
                .description("JWT + Swagger + Flyway + Docker - Complete movie rating system with authentication")
                .version("1.0.0")
                .contact(contact)
                .license(mitLicense);

        Server localServer = new Server()
                .url("http://localhost:8080")
                .description("Local Development Server");

        Server dockerServer = new Server()
                .url("http://localhost:8080")
                .description("Docker Server");

        return new OpenAPI()
                .info(info)
                .servers(List.of(localServer, dockerServer));
    }
}