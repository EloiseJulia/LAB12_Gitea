package com.movies.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Profile({"test", "h2test"})
public class SecurityConfigTest {

    @Bean
    public SecurityFilterChain testFilterChain(HttpSecurity http) throws Exception {
        http
            // ✅ 添加 securityMatcher 限制范围
            .securityMatcher("/api/**", "/h2-console/**", "/health", "/error")
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // 测试环境下允许所有请求
                .anyRequest().permitAll()
            )
            // 允许 H2 控制台的帧
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.disable())
            );

        return http.build();
    }
}