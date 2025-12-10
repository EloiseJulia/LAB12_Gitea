package com.example.Movie.controller;

import com.example.Movie.dto.MovieResponse;
import com.example.Movie.exception.MovieNotFoundException;
import com.example.Movie.model.Movie;
import com.example.Movie.service.MovieService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;
import com.example.Movie.exception.GlobalExceptionHandler;
import org.springframework.context.annotation.Import;
import com.example.Movie.exception.GlobalExceptionHandler;
import java.time.LocalDateTime;
import java.util.Collections;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 纯 Web 层单元测试，无 JPA，无 Security。
 */
@WebMvcTest(controllers = MovieController.class)
@ActiveProfiles("test")
@Import({MovieController.class, GlobalExceptionHandler.class}) // 关键
@ContextConfiguration(classes = MovieController.class) // 只加载控制器
@AutoConfigureMockMvc(addFilters = false)          // 关键：禁用所有过滤器
class MovieControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private MovieService movieService;

    /* ---------- 以下所有测试方法保持原样 ---------- */
    @Test
    void testGetAllMovies_Success() throws Exception {
        MovieResponse resp = new MovieResponse(
                1L, "Inception", "Christopher Nolan", 2010,
                "Sci-Fi", 4.5, 100, 10,
                LocalDateTime.now(), LocalDateTime.now());
        Page<MovieResponse> page = new PageImpl<>(Collections.singletonList(resp));

        when(movieService.getAllMovies(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/movies").param("page", "0").param("size", "10"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.content[0].title").value("Inception"));
    }

    @Test
    void testGetMovieById_Success() throws Exception {
        MovieResponse resp = new MovieResponse(
                1L, "Inception", "Christopher Nolan", 2010,
                "Sci-Fi", 4.5, 100, 10,
                LocalDateTime.now(), LocalDateTime.now());
        when(movieService.getMovieById(1L)).thenReturn(resp);

        mockMvc.perform(get("/api/movies/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(1))
               .andExpect(jsonPath("$.title").value("Inception"));
    }

    @Test
    void testGetMovieById_NotFound() throws Exception {
        when(movieService.getMovieById(999L))
                .thenThrow(new MovieNotFoundException(999L));

        mockMvc.perform(get("/api/movies/999"))
               .andExpect(status().isNotFound())
               .andExpect(jsonPath("$.status").value(404))
               .andExpect(jsonPath("$.error").value("Not Found"))
               .andExpect(jsonPath("$.message").value("Movie with id 999 not found"));
    }

    @Test
    void testGetAverageRating_Success() throws Exception {
        when(movieService.getAverageRating(1L)).thenReturn(4.5);

        mockMvc.perform(get("/api/movies/1/average"))
               .andExpect(status().isOk())
               .andExpect(content().string("4.5"));
    }

    @Test
    void testGetAverageRating_MovieNotFound() throws Exception {
        when(movieService.getAverageRating(999L))
                .thenThrow(new MovieNotFoundException(999L));

        mockMvc.perform(get("/api/movies/999/average"))
               .andExpect(status().isNotFound())
               .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void testGetMoviesByGenre_Success() throws Exception {
        MovieResponse resp = new MovieResponse(
                1L, "Inception", "Christopher Nolan", 2010,
                "Sci-Fi", 4.5, 100, 10,
                LocalDateTime.now(), LocalDateTime.now());
        when(movieService.getMoviesByGenre("Sci-Fi"))
                .thenReturn(Collections.singletonList(resp));

        mockMvc.perform(get("/api/movies/genre/Sci-Fi"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].id").value(1))
               .andExpect(jsonPath("$[0].genre").value("Sci-Fi"));
    }

    @Test
    void testSearchMovies_Success() throws Exception {
        MovieResponse resp = new MovieResponse(
                1L, "Inception", "Christopher Nolan", 2010,
                "Sci-Fi", 4.5, 100, 10,
                LocalDateTime.now(), LocalDateTime.now());
        when(movieService.searchMovies("inception", 10))
                .thenReturn(Collections.singletonList(resp));

        mockMvc.perform(get("/api/movies/search")
                       .param("query", "inception")
                       .param("limit", "10"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].title").value("Inception"));
    }

    @Test
    void testGetTrendingMovies_Success() throws Exception {
        MovieResponse resp = new MovieResponse(
                1L, "Inception", "Christopher Nolan", 2010,
                "Sci-Fi", 4.5, 100, 10,
                LocalDateTime.now(), LocalDateTime.now());
        when(movieService.getTrendingMovies("week", 10))
                .thenReturn(Collections.singletonList(resp));

        mockMvc.perform(get("/api/movies/trending")
                       .param("period", "week")
                       .param("limit", "10"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].title").value("Inception"));
    }

    @Test
    void testCreateMovie_Success() throws Exception {
        String json = """
                {"title":"New Movie","director":"New Director","releaseYear":2023,"genre":"Action"}
                """;
        MovieResponse resp = new MovieResponse(
                1L, "New Movie", "New Director", 2023,
                "Action", 0.0, 0, 0,
                LocalDateTime.now(), LocalDateTime.now());

        when(movieService.createMovie(any(Movie.class))).thenReturn(resp);

        mockMvc.perform(post("/api/movies")
                       .contentType(MediaType.APPLICATION_JSON)
                       .content(json))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.title").value("New Movie"));
    }

    @Test
    void testUpdateMovie_Success() throws Exception {
        String json = """
                {"title":"Updated","director":"Updated Director","releaseYear":2024,"genre":"Drama"}
                """;
        MovieResponse resp = new MovieResponse(
                1L, "Updated", "Updated Director", 2024,
                "Drama", 4.5, 100, 10,
                LocalDateTime.now(), LocalDateTime.now());

        when(movieService.updateMovie(eq(1L), any(Movie.class))).thenReturn(resp);

        mockMvc.perform(put("/api/movies/1")
                       .contentType(MediaType.APPLICATION_JSON)
                       .content(json))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.title").value("Updated"));
    }

    @Test
    void testDeleteMovie_Success() throws Exception {
        doNothing().when(movieService).deleteMovie(1L);

        mockMvc.perform(delete("/api/movies/1"))
               .andExpect(status().isNoContent());
    }

    @Test
    void testGetMovieById_InvalidIdFormat() throws Exception {
        mockMvc.perform(get("/api/movies/abc"))
               .andExpect(status().isBadRequest());
    }

    @Test
    void testGetAverageRating_InvalidIdFormat() throws Exception {
        mockMvc.perform(get("/api/movies/abc/average"))
               .andExpect(status().isBadRequest());
    }

    @Test
    void testPaginationParameters() throws Exception {
        Page<MovieResponse> emptyPage = Page.empty();
        when(movieService.getAllMovies(any(Pageable.class))).thenReturn(emptyPage);

        mockMvc.perform(get("/api/movies")
                       .param("page", "2")
                       .param("size", "5")
                       .param("sort", "title,desc"))
               .andExpect(status().isOk());

        verify(movieService, times(1)).getAllMovies(any(Pageable.class));
    }

    @Test
    void testServiceExceptionHandling() throws Exception {
        when(movieService.getMovieById(1L))
                .thenThrow(new RuntimeException("Database connection failed"));

        mockMvc.perform(get("/api/movies/1"))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.status").value(400))
               .andExpect(jsonPath("$.message").value("Database connection failed"));
    }
}