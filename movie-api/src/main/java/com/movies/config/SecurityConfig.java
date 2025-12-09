package com.movies.config;

import com.movies.security.JwtFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@Profile({"!test", "!h2test"})
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 配置请求匹配和权限
            .authorizeHttpRequests(auth -> auth
                // 公开访问的端点
                .requestMatchers(
                    "/api/auth/**",           // 认证端点
                    "/swagger-ui/**",         // Swagger UI
                    "/swagger-ui.html",       // Swagger UI 主页面
                    "/v3/api-docs/**",        // OpenAPI v3 文档
                    "/api-docs/**",           // API 文档
                    "/webjars/**",            // Webjars 资源
                    "/swagger-resources/**",  // Swagger 资源
                    "/h2-console/**",         // H2 控制台（仅开发）
                    "/h2-console",            // H2 控制台路径
                    "/health",                // 健康检查
                    "/error"                  // 错误页面
                ).permitAll()
                // 需要认证的端点
                .anyRequest().authenticated()
            )
            // 禁用 CSRF（因为使用 JWT）
            .csrf(csrf -> csrf.disable())
            // 启用 H2 控制台的帧选项（仅开发环境需要）
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.sameOrigin())
            )
            // 设置为无状态会话（JWT）
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 添加 JWT 过滤器
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}