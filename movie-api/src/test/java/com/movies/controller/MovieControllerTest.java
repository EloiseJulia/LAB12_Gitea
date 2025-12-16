package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
@DisplayName("MovieController 集成测试")
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @Test
    @DisplayName("GET /api/movies - 应返回电影列表")
    void getAllMovies_ShouldReturnMovieList() throws Exception {
        // Arrange
        MovieResponse movie1 = new MovieResponse(
                1L, "Inception", "Christopher Nolan",
                2010, "Sci-Fi", 4.5, 10);

        MovieResponse movie2 = new MovieResponse(
                2L, "The Godfather", "Francis Ford Coppola",
                1972, "Drama", 4.8, 15);

        when(movieService.getAllMovies())
                .thenReturn(Arrays.asList(movie1, movie2));

        // Act & Assert
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Inception"))
                .andExpect(jsonPath("$[0].averageRating").value(4.5))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("The Godfather"))
                .andExpect(jsonPath("$[1].averageRating").value(4.8));
    }

    @Test
    @DisplayName("GET /api/movies/{id} - 有效ID应返回电影")
    void getMovieById_WithValidId_ShouldReturnMovie() throws Exception {
        // Arrange
        MovieResponse movie = new MovieResponse(
                1L, "Inception", "Christopher Nolan",
                2010, "Sci-Fi", 4.5, 10);

        when(movieService.getMovieById(1L)).thenReturn(movie);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.director").value("Christopher Nolan"))
                .andExpect(jsonPath("$.releaseYear").value(2010))
                .andExpect(jsonPath("$.genre").value("Sci-Fi"))
                .andExpect(jsonPath("$.averageRating").value(4.5))
                .andExpect(jsonPath("$.totalRatings").value(10));
    }

    @Test
    @DisplayName("GET /api/movies/{id} - 控制器处理MovieNotFoundException")
    void getMovieById_WithInvalidId_ShouldReturn404() throws Exception {
        // Arrange
        when(movieService.getMovieById(999L))
                .thenThrow(new com.movies.exception.MovieNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(get("/api/movies/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Movie with id 999 not found"));
    }

    @Test
    @DisplayName("GET /api/movies/{id}/average - 有评分时返回平均分")
    void getAverageRating_WithRatings_ShouldReturnAverage() throws Exception {
        // Arrange
        when(movieService.getAverageRating(1L)).thenReturn(4.5);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("4.5"));
    }

    @Test
    @DisplayName("GET /api/movies/{id}/average - 无评分时返回204")
    void getAverageRating_WithoutRatings_ShouldReturnNoContent() throws Exception {
        // Arrange
        when(movieService.getAverageRating(1L)).thenReturn(null);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/movies/{id}/average - 电影不存在时返回404")
    void getAverageRating_MovieNotFound_ShouldReturn404() throws Exception {
        // Arrange
        when(movieService.getAverageRating(999L))
                .thenThrow(new com.movies.exception.MovieNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(get("/api/movies/999/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @DisplayName("端点URL验证 - 应正确处理所有电影API端点")
    void endpoints_ShouldHandleAllMovieUrls() throws Exception {
        // Arrange
        MovieResponse movie = new MovieResponse(
                1L, "Test Movie", "Test Director",
                2024, "Test", 3.5, 2);

        when(movieService.getAllMovies()).thenReturn(Arrays.asList(movie));
        when(movieService.getMovieById(1L)).thenReturn(movie);
        when(movieService.getAverageRating(1L)).thenReturn(3.5);

        // 测试所有端点
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/movies/1/average"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("内容类型验证 - 应返回正确的Content-Type")
    void responses_ShouldHaveCorrectContentType() throws Exception {
        // Arrange
        MovieResponse movie = new MovieResponse(
                1L, "Test", "Director", 2024, "Genre", 4.0, 5);

        when(movieService.getMovieById(1L)).thenReturn(movie);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}