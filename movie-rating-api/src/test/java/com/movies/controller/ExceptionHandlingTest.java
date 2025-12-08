package com.movies.controller;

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
@DisplayName("Exception Handling Integration Tests")
class ExceptionHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();
    }

    @Test
    @DisplayName("Should return 404 with proper error response when movie not found")
    void testMovieNotFound_ReturnsErrorResponse() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").exists());
    }

    @Test
    @DisplayName("Should return proper error when getting average rating for non-existent movie")
    void testAverageRatingNotFound_ReturnsErrorResponse() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/999/average"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    @DisplayName("Should successfully get average rating when movie exists without ratings")
    void testAverageRating_NoRatings_ReturnsNull() throws Exception {
        // Arrange
        Movie movie = new Movie("The Matrix", "Lana Wachowski", 1999, "Sci-Fi");
        Movie savedMovie = movieRepository.save(movie);

        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}/average", savedMovie.getId()))
                .andExpect(status().isOk());
    }
}
