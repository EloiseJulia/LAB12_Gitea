package com.movies.movie_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger Configuration
 * 
 * Provides interactive API documentation at:
 * - Swagger UI: http://localhost:8080/swagger-ui/index.html
 * - OpenAPI JSON: http://localhost:8080/v3/api-docs
 * 
 * Note: http://localhost:8080/swagger-ui.html will redirect to the correct URL.
 * 
 * This is a bonus feature for the final exam.
 */
@Configuration
public class OpenAPIConfig {

        @Bean
        public OpenAPI movieAPIOpenAPI() {
                Server localServer = new Server();
                localServer.setUrl("http://localhost:8080");
                localServer.setDescription("Local development server");

                Server dockerServer = new Server();
                dockerServer.setUrl("http://localhost:8080");
                dockerServer.setDescription("Docker container server");

                Contact contact = new Contact();
                contact.setName("Terry");
                contact.setEmail("student@example.com");

                License license = new License()
                                .name("Educational Use Only")
                                .url("https://example.com/license");

                Info info = new Info()
                                .title("Movie Rating API")
                                .version("1.0.0")
                                .description("A RESTful API for managing movies and ratings. " +
                                                "Built with Spring Boot, PostgreSQL, and Docker for the System Administration final exam.")
                                .contact(contact)
                                .license(license);

                return new OpenAPI()
                                .info(info)
                                .servers(List.of(localServer, dockerServer));
        }
}
