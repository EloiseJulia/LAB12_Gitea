package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.service.MovieService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @Test
    @DisplayName("GET /api/movies - Success")
    void getAllMovies_ShouldReturnListOfMovies() throws Exception {
        // Arrange
        MovieResponse movie1 = new MovieResponse(1L, "Inception", "Nolan", 2010, "Sci-Fi", 5.0, 1);
        List<MovieResponse> movies = Arrays.asList(movie1);
        when(movieService.getAllMovies()).thenReturn(movies);

        // Act & Assert
        mockMvc.perform(get("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Inception"));
    }

    @Test
    @DisplayName("GET /api/movies/{id} - Not Found")
    void getMovieById_ShouldReturn404_WhenNotFound() throws Exception {
        Long movieId = 99L;
        when(movieService.getMovieById(movieId)).thenThrow(new MovieNotFoundException(movieId));

        mockMvc.perform(get("/api/movies/{id}", movieId))
                .andExpect(status().isNotFound());
    }
}