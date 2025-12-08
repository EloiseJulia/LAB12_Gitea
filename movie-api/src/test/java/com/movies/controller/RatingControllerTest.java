package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RatingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private ObjectMapper objectMapper; // 用于将 Java 对象转换为 JSON 字符串

    private Long testMovieId;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();
        Movie movie = new Movie("Test Movie for Rating", "TD", 2023, "Action");
        movie = movieRepository.save(movie);
        testMovieId = movie.getId();
    }

    // 1. 测试：成功添加评分 (201 CREATED)
    @Test
    @DisplayName("POST /api/ratings should create a rating and return 201")
    void addRating_success() throws Exception {
        String requestBody = String.format("""
            {
                "movieId": %d,
                "userName": "Tester",
                "stars": 5,
                "comment": "Perfect"
            }
            """, testMovieId);

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue())) // 检查 ID 是否生成
                .andExpect(jsonPath("$.stars", is(5)));
    }

    // 2. 测试：验证失败 (400 BAD REQUEST)
    @Test
    @DisplayName("POST /api/ratings with invalid data should return 400 and validation errors")
    void addRating_validationFailure() throws Exception {
        // Stars is 6 (invalid range), userName is blank
        String invalidBody = String.format("""
            {
                "movieId": %d,
                "userName": "",
                "stars": 6
            }
            """, testMovieId);

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Validation Failed")))
                // 验证错误消息中包含 stars 和 userName 的错误信息
                .andExpect(jsonPath("$.message", containsString("stars")))
                .andExpect(jsonPath("$.message", containsString("userName")));
    }
    
    // 3. 测试：为不存在的电影添加评分 (404 NOT FOUND)
    @Test
    @DisplayName("POST /api/ratings for non-existent movie should return 404")
    void addRating_movieNotFound() throws Exception {
        String requestBody = """
            {
                "movieId": 999,
                "userName": "Tester",
                "stars": 4
            }
            """;

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("Movie with id 999 not found")));
    }
}