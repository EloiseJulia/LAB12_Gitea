package com.movies.movie_api.config; 

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI movieApiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Movie Rating API")
                        .description("Final Exam Project - System Administration & DevOps")
                        .version("1.0.0"));
    }
}