package com.movies.movie_api.controller;

import com.movies.movie_api.model.Movie;
import com.movies.movie_api.repository.MovieRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.*;

// 启动真实环境，但不强制监听 Web 端口，减少依赖报错的概率
@SpringBootTest
// 每次测试后清理环境
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class MovieControllerIntegrationTest {

    // 注入 Controller，如果 Spring 启动失败，这里会报错
    @Autowired
    private MovieController movieController;

    // 注入 Repository，用于测试数据库集成
    @Autowired
    private MovieRepository movieRepository;

    // --- 测试 1: 验证上下文加载 (Context Load) ---
    // 只要这个测试通过，说明 App、H2 数据库、Bean 配置都没问题
    @Test
    @DisplayName("Integration: Application Context and Controller should load")
    void contextLoads() {
        // 断言 controller 不为空，说明被 Spring 成功管理了
        assertNotNull(movieController, "MovieController should be injected");
    }

@Test
    @DisplayName("Integration: Should save and retrieve data from database")
    void shouldPersistToDatabase() {
        // Arrange
        Movie movie = new Movie("Test Movie", "Director", 2024, "Action");
        
        // Act
        // 1. save 方法会返回保存后的对象（包含生成的 ID）
        Movie savedMovie = movieRepository.save(movie);
        
        // 2. 根据刚才生成的 ID 去查，而不是简单粗暴地取 get(0)
        Movie found = movieRepository.findById(savedMovie.getId()).orElse(null);

        // Assert
        assertNotNull(found);
        assertEquals("Test Movie", found.getTitle());
    }
}