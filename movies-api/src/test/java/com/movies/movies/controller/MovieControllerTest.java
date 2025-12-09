package com.movies.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.movies.dto.AddRatingRequest;
import com.movies.movies.model.Movie;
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
@DisplayName("MovieController Integration Tests")
class MovieControllerTest {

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
    @DisplayName("GET /api/movies should return all movies")
    @WithMockUser
    void getAllMovies_ShouldReturnAllMovies() throws Exception {
        // Arrange
        Movie movie2 = new Movie("Second Movie", "Another Director", 2022, "Drama");
        movieRepository.save(movie2);

        // Act & Assert
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Test Movie")))
                .andExpect(jsonPath("$[1].title", is("Second Movie")));
    }

    @Test
    @DisplayName("GET /api/movies/{id} should return movie by id")
    @WithMockUser
    void getMovieById_WhenMovieExists_ShouldReturnMovie() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}", savedMovie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(savedMovie.getId().intValue())))
                .andExpect(jsonPath("$.title", is("Test Movie")))
                .andExpect(jsonPath("$.director", is("Test Director")))
                .andExpect(jsonPath("$.releaseYear", is(2023)))
                .andExpect(jsonPath("$.genre", is("Action")));
    }

    @Test
    @DisplayName("GET /api/movies/{id} should return 404 when movie not found")
    @WithMockUser
    void getMovieById_WhenMovieNotFound_ShouldReturn404() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}", 99999L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    @DisplayName("GET /api/movies/{id}/average should return null when no ratings")
    @WithMockUser
    void getAverageRating_WhenNoRatings_ShouldReturnNull() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}/average", savedMovie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("POST /api/ratings should create a new rating")
    @WithMockUser
    void addRating_ShouldCreateNewRating() throws Exception {
        // Arrange
        AddRatingRequest request = new AddRatingRequest(
                savedMovie.getId(),
                "TestUser",
                5,
                "Excellent movie!");

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userName", is("TestUser")))
                .andExpect(jsonPath("$.stars", is(5)))
                .andExpect(jsonPath("$.comment", is("Excellent movie!")));
    }

    @Test
    @DisplayName("POST /api/ratings should return 400 for invalid rating")
    @WithMockUser
    void addRating_WithInvalidStars_ShouldReturn400() throws Exception {
        // Arrange - stars out of range (should be 1-5)
        AddRatingRequest request = new AddRatingRequest(
                savedMovie.getId(),
                "TestUser",
                6, // Invalid: exceeds maximum of 5
                "Comment");

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/ratings should return 404 for non-existent movie")
    @WithMockUser
    void addRating_WithNonExistentMovie_ShouldReturn404() throws Exception {
        // Arrange
        AddRatingRequest request = new AddRatingRequest(
                99999L, // Non-existent movie ID
                "TestUser",
                5,
                "Comment");

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/ratings/movie/{movieId} should return ratings for movie")
    @WithMockUser
    void getRatingsByMovie_ShouldReturnRatings() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/{movieId}", savedMovie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));
    }
}
