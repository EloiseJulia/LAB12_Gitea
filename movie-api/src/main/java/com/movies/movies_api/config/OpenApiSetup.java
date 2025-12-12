package com.movies.movies_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiSetup {

    @Bean
    public OpenAPI movieApiDocumentation() {
        return new OpenAPI()
                .info(new Info()
                        .title("Movie Rating API")
                        .description("Final Exam API for managing movies and ratings.")
                        .version("1.0.0"));
    }
}