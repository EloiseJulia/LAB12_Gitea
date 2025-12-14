package com.movies.Movie.controller;

import com.movies.Movie.dto.MovieResponse;
import com.movies.Movie.model.Movie;
import com.movies.Movie.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
public class MovieControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    private Movie movie;
    private MovieResponse movieResponse;

    @Test
    void createMovie_ShouldReturnCreatedStatus() throws Exception {
        // Arrange
        movie = new Movie(null, "Inception", "Sci-Fi", 2010, List.of());
        movieResponse = new MovieResponse(1L, "Inception", "Sci-Fi", 2010, 0.0, List.of());
        
        when(movieService.createMovie(any(Movie.class))).thenReturn(movieResponse);

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Inception\",\"genre\":\"Sci-Fi\",\"releaseYear\":2010}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Inception"));
    }

    @Test
    void getMovieById_WhenMovieExists_ShouldReturnOkStatus() throws Exception {
        // Arrange
        movieResponse = new MovieResponse(1L, "Inception", "Sci-Fi", 2010, 0.0, List.of());
        when(movieService.getMovieById(1L)).thenReturn(movieResponse);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.genre").value("Sci-Fi"))
                .andExpect(jsonPath("$.averageRating").value(0.0));
    }

    @Test
    void getMovieById_WhenMovieDoesNotExist_ShouldReturnNotFoundStatus() throws Exception {
        // Arrange
        when(movieService.getMovieById(99L)).thenThrow(new com.movies.Movie.exception.MovieNotFoundException(99L));

        // Act & Assert
        mockMvc.perform(get("/api/movies/99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Movie with ID 99 not found"));
    }
}