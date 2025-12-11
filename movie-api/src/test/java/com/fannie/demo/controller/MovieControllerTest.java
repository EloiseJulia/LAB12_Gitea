package com.fannie.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fannie.demo.model.Movie;
import com.fannie.demo.service.MovieService;
import com.fannie.demo.service.RatingService;
import com.fannie.demo.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class) // 只加载 Controller 相关的 beans
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc; // 用于模拟 HTTP 请求

    @Autowired
    private ObjectMapper objectMapper; // 用于对象和 JSON 转换

    @MockBean
    private MovieService movieService; // 模拟 Service 层依赖

    @MockBean
    private RatingService ratingService; // 模拟 Service 层依赖

    private final Long MOVIE_ID = 1L;

    // 1. 集成测试：测试成功创建电影 (POST /api/movies)
    @Test
    void shouldCreateMovieSuccessfully() throws Exception {
        // Arrange
        Movie newMovie = new Movie(null, "The Matrix", "Sci-Fi");
        Movie savedMovie = new Movie(MOVIE_ID, "The Matrix", "Sci-Fi");
        when(movieService.save(any(Movie.class))).thenReturn(savedMovie);

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newMovie)))
                .andExpect(status().isCreated()) // 验证状态码 201 Created
                .andExpect(jsonPath("$.id").value(MOVIE_ID))
                .andExpect(jsonPath("$.title").value("The Matrix"));

        verify(movieService, times(1)).save(any(Movie.class));
    }

    // 2. 集成测试：测试查找不存在的电影时返回 404 (GET /api/movies/{id})
    @Test
    void shouldReturn404WhenMovieNotFound() throws Exception {
        // Arrange
        // 当 Service 抛出 ResourceNotFoundException 时
        when(movieService.findById(MOVIE_ID)).thenThrow(
                new ResourceNotFoundException("Movie not found"));

        // Act & Assert
        mockMvc.perform(get("/api/movies/" + MOVIE_ID)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound()); // 验证状态码 404 Not Found

        verify(movieService, times(1)).findById(MOVIE_ID);
    }
}