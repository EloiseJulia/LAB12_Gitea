// 文件路径: movie-api/src/test/java/com/movies/controller/MovieControllerTest.java
package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.AddRatingRequest;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc // 启用 MockMvc
@Transactional // 确保每个测试后的数据库操作被回滚 (重要!)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private ObjectMapper objectMapper; // 用于将 Java 对象转换为 JSON 字符串

    private Long testMovieId;
    
    // 在每个测试前插入一个电影，确保数据库中有数据供测试使用
    @BeforeEach
    void setUp() {
        Movie movie = new Movie("Dune", "Denis Villeneuve", 2021, "Sci-Fi");
        movie = movieRepository.save(movie);
        this.testMovieId = movie.getId();
    }

    // 测试 1: 成功获取电影列表 (GET /api/movies)
    @Test
    void whenGetAllMovies_thenReturnOkAndList() throws Exception {
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk()) // 预期 HTTP 200 OK
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].title", is("Inception")));
    }

    // 测试 2: 获取不存在的电影 (GET /api/movies/{id} - 异常处理 404)
    @Test
    void whenGetMovieById_NotFound_thenReturn404() throws Exception {
        mockMvc.perform(get("/api/movies/9999"))
                .andExpect(status().isNotFound()) // 预期 HTTP 404
                .andExpect(jsonPath("$.message", containsString("not found"))); // 验证错误信息格式
    }
    
    // 测试 3: 成功添加一个有效评分 (POST /api/movies/ratings - 201 Created)
    @Test
    void whenAddRating_WithValidRequest_thenReturn201Created() throws Exception {
        AddRatingRequest validRequest = new AddRatingRequest(testMovieId, "TestUser", 5, "Excellent");
        String requestJson = objectMapper.writeValueAsString(validRequest);

        mockMvc.perform(post("/api/movies/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isCreated()) // 预期 HTTP 201 Created
                .andExpect(jsonPath("$.stars", is(5)))
                .andExpect(jsonPath("$.userName", is("TestUser")));
    }

    // 测试 4: 尝试添加无效评分 (POST /api/movies/ratings - 验证失败 400)
    @Test
    void whenAddRating_WithInvalidScore_thenReturn400BadRequest() throws Exception {
        // 评分 stars=6 超过最大值 5
        AddRatingRequest invalidRequest = new AddRatingRequest(testMovieId, "TestUser", 6, "Bad score"); 
        String requestJson = objectMapper.writeValueAsString(invalidRequest);

        mockMvc.perform(post("/api/movies/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isBadRequest()) // 预期 HTTP 400 Bad Request
                .andExpect(jsonPath("$.error", is("Validation Failed")))
                .andExpect(jsonPath("$.message", containsString("Rating")));
    }
}