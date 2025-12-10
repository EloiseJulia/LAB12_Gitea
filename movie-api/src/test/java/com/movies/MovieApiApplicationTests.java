package com.movies;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test") // ✅ 使用 test 配置，避免 initData 执行
class MovieApiApplicationTests {

    @Test
    void contextLoads() {
        // 仅测试 Spring 上下文是否能启动
    }
}
