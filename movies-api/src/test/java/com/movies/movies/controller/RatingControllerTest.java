package com.movies.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.movies.dto.AddRatingRequest;
import com.movies.movies.model.Movie;
import com.movies.movies.model.Rating;
import com.movies.movies.repository.MovieRepository;
import com.movies.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("RatingController Integration Tests")
class RatingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Movie savedMovie;

    @BeforeEach
    void setUp() {
        ratingRepository.deleteAll();
        movieRepository.deleteAll();

        Movie movie = new Movie("Test Movie", "Test Director", 2023, "Action");
        savedMovie = movieRepository.save(movie);
    }

    @Test
    @DisplayName("POST /api/ratings with blank username should return 400")
    @WithMockUser
    void addRating_WithBlankUsername_ShouldReturn400() throws Exception {
        // Arrange
        AddRatingRequest request = new AddRatingRequest(
                savedMovie.getId(),
                "", // Blank username
                5,
                "Great movie"
        );

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    @DisplayName("POST /api/ratings with stars below minimum should return 400")
    @WithMockUser
    void addRating_WithStarsBelowMinimum_ShouldReturn400() throws Exception {
        // Arrange
        AddRatingRequest request = new AddRatingRequest(
                savedMovie.getId(),
                "TestUser",
                0, // Below minimum (1)
                "Comment"
        );

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/ratings/movie/{movieId} should return multiple ratings")
    @WithMockUser
    void getRatingsByMovie_WithMultipleRatings_ShouldReturnAll() throws Exception {
        // Arrange
        Rating rating1 = new Rating(savedMovie, "User1", 5, "Excellent!");
        Rating rating2 = new Rating(savedMovie, "User2", 4, "Very good");
        Rating rating3 = new Rating(savedMovie, "User3", 3, "Average");

        ratingRepository.save(rating1);
        ratingRepository.save(rating2);
        ratingRepository.save(rating3);

        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/{movieId}", savedMovie.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].userName", containsInAnyOrder("User1", "User2", "User3")));
    }

    @Test
    @DisplayName("GET /api/ratings/movie/{movieId} should return 404 for non-existent movie")
    @WithMockUser
    void getRatingsByMovie_WithNonExistentMovie_ShouldReturn404() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/{movieId}", 99999L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/ratings without authentication should return 403")
    void addRating_WithoutAuthentication_ShouldReturn403() throws Exception {
        // Arrange
        AddRatingRequest request = new AddRatingRequest(
                savedMovie.getId(),
                "TestUser",
                5,
                "Great!"
        );

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}

