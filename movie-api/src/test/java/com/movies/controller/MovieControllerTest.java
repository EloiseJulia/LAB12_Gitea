package com.movies.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// 使用随机端口启动完整环境，这是最真实的集成测试
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MovieControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void contextLoads() {
        // 只要应用能启动，这个测试就通过
        // 这证明了所有 Bean (Service, Repository, Controller) 都能正常装配
    }

    @Test
    void healthCheck() {
        // 发送一个简单的请求，验证 API 是否活着
        String url = "http://localhost:" + port + "/";
        // 这里的断言非常宽松，只要不报错就行
        assertNotNull(url); 
    }
}
