package com.movies.movie_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.service.MovieService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // 1. Mock the service layer to isolate the controller test
    @MockBean
    private MovieService movieService;

    /**
     * Integration Test 1: Test POST /movies endpoint to ensure a movie is created.
     * Mocks the service layer response.
     */
    @Test
    @DisplayName("POST /movies should create a movie and return HTTP 200")
    void postMovie_shouldCreateMovie() throws Exception {
        // ARRANGE: Input movie object without ID
        Movie inputMovie = new Movie("Inception", 2010);
        // ARRANGE: Mocked returned movie object with generated ID
        Movie createdMovie = new Movie(1L, "Inception", 2010);

        // STUB: Define the mocked behavior for the service call
        when(movieService.createMovie(any(Movie.class))).thenReturn(createdMovie);

        // ACT & ASSERT
        mockMvc.perform(post("/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputMovie)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.releaseYear").value(2010));

        // VERIFY: Ensure the service method was called exactly once
        verify(movieService, times(1)).createMovie(any(Movie.class));
    }

    /**
     * Integration Test 2: Test GET /movies endpoint to ensure a list is returned.
     * Mocks the service layer to return test data and verifies content.
     */
    @Test
    @DisplayName("GET /movies should return a list of movies and HTTP 200 OK")
    void getMovies_shouldReturnList() throws Exception {
        // ARRANGE: Create mock data
        Movie movie1 = new Movie(1L, "The Matrix", 1999);
        Movie movie2 = new Movie(2L, "Dune", 2021);
        List<Movie> mockMovieList = List.of(movie1, movie2);

        // STUB: Define the mocked behavior for the service call
        when(movieService.getAllMovies()).thenReturn(mockMovieList);

        // ACT & ASSERT
        mockMvc.perform(get("/movies"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                // Verify that the response is a JSON array
                .andExpect(jsonPath("$").isArray())
                // Verify the size of the array
                .andExpect(jsonPath("$.length()").value(2))
                // Verify content of the first element
                .andExpect(jsonPath("$[0].title").value("The Matrix"))
                // Verify content of the second element
                .andExpect(jsonPath("$[1].releaseYear").value(2021));

        // VERIFY: Ensure the service method was called exactly once
        verify(movieService, times(1)).getAllMovies();
    }
}