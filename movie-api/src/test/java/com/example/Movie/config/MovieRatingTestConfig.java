package com.example.Movie.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * 专门用于MovieRatingApiApplicationTests和MovieApiIntegrationTest的测试配置
 * 放在test目录下，不会影响主代码编译
 */
@TestConfiguration
public class MovieRatingTestConfig {
    
    @Bean
    @Primary
    public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()
            );
        return http.build();
    }
    
    @Bean
    @Primary
    public UsernamePasswordAuthenticationFilter mockJwtFilter() {
        // 返回一个不进行任何认证的过滤器
        return new UsernamePasswordAuthenticationFilter();
    }
}
