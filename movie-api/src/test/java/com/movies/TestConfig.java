package com.movies.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@TestConfiguration
@Order(1)
public class TestConfig implements WebMvcConfigurer {
    
    // Add any test-specific configuration here
    
    @Bean
    @Primary
    public String testProfile() {
        return "test";
    }
}