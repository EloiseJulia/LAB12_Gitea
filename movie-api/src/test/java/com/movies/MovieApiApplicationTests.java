package com.movies;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class MovieApiApplicationTests {

    @Test
    void contextLoads() {
        // 验证 Spring Context 能启动
    }
}
