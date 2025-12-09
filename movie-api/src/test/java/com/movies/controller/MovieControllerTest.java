package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    private MovieResponse dummyResponse(Long id, String title) {
        return new MovieResponse(id, title, "dir", 2020, "genre", 4.5, 9);
    }

    @Test
    void getAllMovies_ok() throws Exception {
        when(movieService.getAllMovies())
                .thenReturn(List.of(dummyResponse(1L, "A"), dummyResponse(2L, "B")));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("A"))
                .andExpect(jsonPath("$[1].title").value("B"));
    }

    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() throws Exception {
        // Arrange
        MovieResponse movie = new MovieResponse(
                1L, "Inception", "Christopher Nolan", 2010,
                "Sci-Fi", 4.5, 2);

        when(movieService.getMovieById(1L)).thenReturn(movie);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.director").value("Christopher Nolan"))
                .andExpect(jsonPath("$.averageRating").value(4.5));
    }

    @Test
    void getMovieById_WithInvalidId_ShouldReturn404() throws Exception {
        // Arrange
        when(movieService.getMovieById(999L))
                .thenThrow(new com.movies.exception.MovieNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(get("/api/movies/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAverageRating_ShouldReturnAverage() throws Exception {
        // Arrange
        when(movieService.getAverageRating(1L)).thenReturn(4.5);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1/average"))
                .andExpect(status().isOk())
                .andExpect(content().string("4.5"));
    }

    @Test
    void getAverageRating_WithNoRatings_ShouldReturnNull() throws Exception {
        // Arrange
        when(movieService.getAverageRating(2L)).thenReturn(null);

        // Act & Assert
        mockMvc.perform(get("/api/movies/2/average"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }
}