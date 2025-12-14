package com.movies.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@Configuration
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT", description = "Paste the JWT token only (no 'Bearer ' prefix); Swagger will add it.")
@OpenAPIDefinition(security = { @SecurityRequirement(name = "bearerAuth") })
public class OpenApiConfig {
    // Registers the bearer auth scheme so Swagger UI shows the Authorize button.
}
