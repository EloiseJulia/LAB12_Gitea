package com.movies.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI movieApiOpenAPI() {
        Server localServer = new Server();
        localServer.setUrl("http://localhost:8080");
        localServer.setDescription("Development server");

        Contact contact = new Contact();
        contact.setName("Chen Zihan");
        contact.setEmail("student@example.com");

        Info info = new Info()
                .title("Movie Rating API")
                .version("1.0.0")
                .description("Production-ready Movie Rating API with automated testing, " +
                        "containerized deployment, and CI/CD pipeline. " +
                        "Built for System Administration & DevOps course.")
                .contact(contact);

        return new OpenAPI()
                .info(info)
                .servers(List.of(localServer));
    }
}
