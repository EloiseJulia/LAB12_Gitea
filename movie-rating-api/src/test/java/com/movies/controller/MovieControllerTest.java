package com.movies.controller;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("MovieController Integration Tests")
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();
    }

    @Test
    @DisplayName("Should retrieve all movies successfully")
    void testGetAllMovies_Success() throws Exception {
        // Arrange
        Movie movie1 = new Movie("The Matrix", "Lana Wachowski", 1999, "Sci-Fi");
        Movie movie2 = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movieRepository.save(movie1);
        movieRepository.save(movie2);

        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", equalTo("The Matrix")))
                .andExpect(jsonPath("$[1].title", equalTo("Inception")))
                .andExpect(jsonPath("$[0].director", equalTo("Lana Wachowski")))
                .andExpect(jsonPath("$[0].releaseYear", equalTo(1999)));
    }

    @Test
    @DisplayName("Should retrieve empty list when no movies exist")
    void testGetAllMovies_Empty() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Should retrieve movie by valid ID")
    void testGetMovieById_Success() throws Exception {
        // Arrange
        Movie movie = new Movie("The Matrix", "Lana Wachowski", 1999, "Sci-Fi");
        Movie savedMovie = movieRepository.save(movie);

        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}", savedMovie.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", equalTo(savedMovie.getId().intValue())))
                .andExpect(jsonPath("$.title", equalTo("The Matrix")))
                .andExpect(jsonPath("$.director", equalTo("Lana Wachowski")))
                .andExpect(jsonPath("$.releaseYear", equalTo(1999)))
                .andExpect(jsonPath("$.genre", equalTo("Sci-Fi")));
    }

    @Test
    @DisplayName("Should return 404 when movie not found")
    void testGetMovieById_NotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error", notNullValue()));
    }
}
