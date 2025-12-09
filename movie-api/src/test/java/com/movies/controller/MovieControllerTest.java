package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.MovieResponse;
import com.movies.model.Movie;
import com.movies.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllMovies_ShouldReturnJsonArray() throws Exception {
        MovieResponse movie1 = new MovieResponse(1L, "Inception", "Christopher Nolan", 2010, "Sci-Fi", 4.5, 10);
        when(movieService.getAllMovies()).thenReturn(Arrays.asList(movie1));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Inception"));
    }

    @Test
    void getMovieById_WhenExists_ShouldReturnMovie() throws Exception {
        MovieResponse movie = new MovieResponse(1L, "Inception", "Christopher Nolan", 2010, "Sci-Fi", 4.5, 10);
        when(movieService.getMovieById(1L)).thenReturn(movie);

        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Inception"));
    }

    @Test
    void createMovie_ShouldReturnCreatedMovie() throws Exception {
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        when(movieService.createMovie(any(Movie.class))).thenReturn(movie);

        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Inception"));
    }
}
