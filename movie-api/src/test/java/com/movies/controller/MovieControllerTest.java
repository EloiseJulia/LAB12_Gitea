package com.movies.controller;

import com.movies.dto.AddRatingRequest;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional; // ← 新增

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 使用 H2 内存库，无需 Docker
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2test")
@Transactional // ← 关键：同一事务内完成请求，懒加载可用
class MovieControllerITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovieRepository movieRepository;

    /* ---------- 测试用例 ---------- */

    @Test
    void return404WhenMovieNotFound() throws Exception {
        mockMvc.perform(get("/api/movies/{id}", 999))
               .andExpect(status().isNotFound())
               .andExpect(jsonPath("$.message").value("Movie with id 999 not found"));
    }

    @Test
    void addRatingReturns201() throws Exception {
        // 预置一部电影
        Movie movie = movieRepository.save(
                new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));

        String body = objectMapper.writeValueAsString(
                new AddRatingRequest(movie.getId(), "Alice", 5, "Mind-blowing"));

        mockMvc.perform(post("/api/ratings")
                       .contentType(MediaType.APPLICATION_JSON)
                       .content(body))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.stars").value(5))
               .andExpect(jsonPath("$.userName").value("Alice"));
    }

    @Test
    void getAllMoviesReturns200() throws Exception {
        mockMvc.perform(get("/api/movies"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getMovieByIdReturns200() throws Exception {
        Movie movie = movieRepository.save(
                new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));

        mockMvc.perform(get("/api/movies/{id}", movie.getId()))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(movie.getId()))
               .andExpect(jsonPath("$.title").value("Inception"));
    }
}