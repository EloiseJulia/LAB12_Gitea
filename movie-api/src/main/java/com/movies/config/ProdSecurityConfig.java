package com.movies.config;

import com.movies.security.JwtFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@Profile("!test")
public class ProdSecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // 使用 antMatchers 风格的简单配�?
                .requestMatchers(
                    // 认证端点
                    "/api/auth/**",
                    
                    // 调试端点
                    "/api/debug/**",
                    
                    // 测试端点
                    "/api/test/**",
                    
                    // OpenAPI/Swagger 文档相关路径 - 完整列表
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/v3/api-docs",
                    "/swagger-resources/**",
                    "/swagger-resources",
                    "/configuration/ui",
                    "/configuration/security",
                    "/webjars/**",
                    "/swagger-ui/index.html",
                    "/swagger-ui/swagger-initializer.js",
                    
                    // H2 数据库控制台（开发环境）
                    "/h2-console/**",
                    
                    // 健康检查端�?
                    "/health/**",
                    "/health",
                    
                    // 错误处理 - 非常重要�?
                    "/error",
                    "/error/**",
                    
                    // 图标
                    "/favicon.ico"
                ).permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
            );

        return http.build();
    }
}
