package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.repository.MovieRepository; // 新增导入
import com.movies.repository.RatingRepository; // 新增导入
import com.movies.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    // --- 新增部分：为了满足主程序启动时的依赖 ---
    @MockBean
    private MovieRepository movieRepository;

    @MockBean
    private RatingRepository ratingRepository;
    // ------------------------------------------

    // 辅助方法
    private MovieResponse createMockResponse(Long id, String title) {
        return new MovieResponse(
            id, title, "Director", 2023, "Sci-Fi", 4.5, 10
        );
    }

    @Test
    void shouldReturnAllMovies() throws Exception {
        // 1. 模拟 Service 返回的数据
        List<MovieResponse> movies = Arrays.asList(
            createMockResponse(1L, "Movie A"),
            createMockResponse(2L, "Movie B")
        );
        given(movieService.getAllMovies()).willReturn(movies);

        // 2. 发起 GET 请求并验证
        mockMvc.perform(get("/api/movies"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size()").value(2))
            .andExpect(jsonPath("$[0].title").value("Movie A"));
    }

    @Test
    void shouldReturnMovieById() throws Exception {
        MovieResponse movie = createMockResponse(1L, "Inception");
        given(movieService.getMovieById(1L)).willReturn(movie);

        mockMvc.perform(get("/api/movies/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.title").value("Inception"));
    }

    @Test
    void shouldReturnAverageRating() throws Exception {
        given(movieService.getAverageRating(1L)).willReturn(4.5);

        mockMvc.perform(get("/api/movies/1/average"))
            .andExpect(status().isOk())
            .andExpect(content().string("4.5"));
    }
}