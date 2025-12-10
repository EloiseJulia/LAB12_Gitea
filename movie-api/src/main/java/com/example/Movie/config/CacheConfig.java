package com.example.Movie.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("dev")  // 只在 dev 环境启用缓存
@EnableCaching
public class CacheConfig {
    // 缓存配置
}