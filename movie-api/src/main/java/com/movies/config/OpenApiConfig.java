package com.movies.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI movieApiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Movie Rating API")
                        .description("Production-ready Movie Rating API with Docker and CI/CD")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Movie API Team")
                                .email("api@movies.com")));
    }
}

