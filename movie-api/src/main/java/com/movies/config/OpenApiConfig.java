package com.movies.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    
    @Value("${server.port:8080}")
    private String serverPort;
    
    @Bean
    public OpenAPI movieRatingOpenAPI() {
        Server localServer = new Server()
                .url("http://localhost:" + serverPort)
                .description("Local Development Server");
        
        Server productionServer = new Server()
                .url("https://api.movies.example.com")
                .description("Production Server");
        
        Contact contact = new Contact()
                .name("Movie API Team")
                .email("support@movies.com")
                .url("https://movies.example.com");
        
        License mitLicense = new License()
                .name("MIT License")
                .url("https://opensource.org/licenses/MIT");
        
        Info info = new Info()
                .title("Movie Rating API")
                .version("1.0.0")
                .description("A production-ready REST API for movie ratings")
                .contact(contact)
                .license(mitLicense);
        
        return new OpenAPI()
                .info(info)
                .servers(List.of(localServer, productionServer));
    }
}