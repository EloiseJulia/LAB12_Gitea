// movie-api/src/test/java/com/movies/movie_api/controller/MovieControllerTest.java
package com.movies.movie_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.movie_api.dto.MovieResponse;
import com.movies.movie_api.service.MovieService;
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
    void getAllMovies_shouldReturnListOfMovieResponses() throws Exception {
        // Arrange
        MovieResponse movie1 = new MovieResponse(1L, "Inception", "Nolan", 2010, "Sci-Fi", 4.5, 2);
        MovieResponse movie2 = new MovieResponse(2L, "Amelie", "Jeunet", 2001, "Romance", null, 0);
        List<MovieResponse> movies = Arrays.asList(movie1, movie2);
        when(movieService.getAllMovies()).thenReturn(movies);

        // Act & Assert
        mockMvc.perform(get("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Inception"))
                .andExpect(jsonPath("$[1].title").value("Amelie"));
    }

    @Test
    void getMovieById_shouldReturnMovieResponse_whenIdExists() throws Exception {
        // Arrange
        MovieResponse movie = new MovieResponse(1L, "Inception", "Nolan", 2010, "Sci-Fi", 4.5, 2);
        when(movieService.getMovieById(1L)).thenReturn(movie);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Inception"));
    }
}