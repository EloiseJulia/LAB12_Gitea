package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MovieService movieService;

    @Test
    void getAllMovies_ShouldReturnMovies() throws Exception {
        // Arrange
        MovieResponse movie1 = new MovieResponse();
        movie1.setId(1L);
        movie1.setTitle("Inception");
        movie1.setAverageRating(4.5);

        MovieResponse movie2 = new MovieResponse();
        movie2.setId(2L);
        movie2.setTitle("The Matrix");
        movie2.setAverageRating(4.8);

        List<MovieResponse> movies = Arrays.asList(movie1, movie2);

        when(movieService.getAllMovies()).thenReturn(movies);

        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Inception"))
                .andExpect(jsonPath("$[1].title").value("The Matrix"));
    }

    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() throws Exception {
        // Arrange
        MovieResponse movie = new MovieResponse();
        movie.setId(1L);
        movie.setTitle("Inception");
        movie.setDirector("Christopher Nolan");
        movie.setAverageRating(4.5);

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
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Movie Not Found"));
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