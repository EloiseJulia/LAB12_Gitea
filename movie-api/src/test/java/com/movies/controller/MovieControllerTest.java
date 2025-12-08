package com.movies.controller;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest // 启动完整的 Spring Boot 容器
@AutoConfigureMockMvc // 配置 MockMvc 来模拟 HTTP 请求
@Transactional // 确保每个测试后的数据库操作都会回滚，保持测试的独立性
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;
    
    private Long testMovieId;

    @BeforeEach
    void setUp() {
        // 每次测试前清空并插入测试数据
        movieRepository.deleteAll();
        Movie movie = new Movie("Test Movie", "Test Director", 2023, "Test Genre");
        movie = movieRepository.save(movie); // 保存到 H2 DB
        testMovieId = movie.getId();
    }

    // 1. 测试：成功获取单个电影详情 (200 OK)
    @Test
    @DisplayName("GET /api/movies/{id} should return movie details")
    void getMovieById_success() throws Exception {
        mockMvc.perform(get("/api/movies/{id}", testMovieId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(testMovieId.intValue())))
                .andExpect(jsonPath("$.title", is("Test Movie")))
                .andExpect(jsonPath("$.averageRating", is(nullValue())));
    }
    
    // 2. 测试：找不到电影时返回 404 NOT FOUND (验证全局异常处理器)
    @Test
    @DisplayName("GET /api/movies/{id} for non-existent ID should return 404")
    void getMovieById_notFound() throws Exception {
        mockMvc.perform(get("/api/movies/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                // 验证 ErrorResponse 结构和内容
                .andExpect(jsonPath("$.status", is(404))) 
                .andExpect(jsonPath("$.message", is("Movie with id 999 not found")));
    }
    
    // 3. 测试：成功获取所有电影 (200 OK)
    @Test
    @DisplayName("GET /api/movies should return all movies")
    void getAllMovies_success() throws Exception {
        // Arrange: 插入第二个电影
        movieRepository.save(new Movie("Movie 2", "D2", 2000, "Action"));
        
        // Act & Assert: 此时数据库应该有 2 条记录
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(2))); 
    }
}