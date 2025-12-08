package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.AddRatingRequest;
import com.movies.dto.LoginRequest;
import com.movies.dto.LoginResponse;
import com.movies.dto.RegisterRequest;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.movies.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for exception handling scenarios.
 * Validates that the API returns proper error responses.
 */
@SpringBootTest
@AutoConfigureMockMvc
@SuppressWarnings("null")
class ExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private UserRepository userRepository;

    private String authToken;
    private Movie savedMovie;

    @BeforeEach
    void setUp() throws Exception {
        // Clean database
        movieRepository.deleteAll();
        userRepository.deleteAll();

        // Create test movie
        savedMovie = movieRepository.save(new Movie("Test Movie", "Test Director", 2024, "Drama"));

        // Register and login to get auth token
        RegisterRequest registerRequest = new RegisterRequest("exceptionuser", "password123", "exception@test.com");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk());

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("exceptionuser");
        loginRequest.setPassword("password123");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        authToken = objectMapper.readValue(responseBody, LoginResponse.class).getToken();
    }

    @Test
    @DisplayName("Should return 404 with proper error response for non-existent movie")
    void shouldReturn404ForNonExistentMovie() throws Exception {
        mockMvc.perform(get("/api/movies/99999")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("99999")))
                .andExpect(jsonPath("$.path", is("/api/movies/99999")));
    }

    @Test
    @DisplayName("Should return 400 with validation errors for invalid rating request")
    void shouldReturn400ForInvalidRatingRequest() throws Exception {
        // Create invalid request with missing required fields
        AddRatingRequest invalidRequest = new AddRatingRequest();
        invalidRequest.setMovieId(savedMovie.getId());
        // Missing userName and stars

        mockMvc.perform(post("/api/ratings")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    @DisplayName("Should return 400 when rating stars exceed maximum")
    void shouldReturn400ForExcessiveStars() throws Exception {
        AddRatingRequest invalidRequest = new AddRatingRequest();
        invalidRequest.setMovieId(savedMovie.getId());
        invalidRequest.setUserName("TestUser");
        invalidRequest.setStars(10); // Max is 5
        invalidRequest.setComment("Invalid rating");

        mockMvc.perform(post("/api/ratings")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    @DisplayName("Should return 400 when rating stars are below minimum")
    void shouldReturn400ForNegativeStars() throws Exception {
        AddRatingRequest invalidRequest = new AddRatingRequest();
        invalidRequest.setMovieId(savedMovie.getId());
        invalidRequest.setUserName("TestUser");
        invalidRequest.setStars(0); // Min is 1
        invalidRequest.setComment("Invalid rating");

        mockMvc.perform(post("/api/ratings")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    @DisplayName("Should return 404 when adding rating to non-existent movie")
    void shouldReturn404WhenAddingRatingToNonExistentMovie() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(99999L);
        request.setUserName("TestUser");
        request.setStars(5);
        request.setComment("Great movie!");

        mockMvc.perform(post("/api/ratings")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("99999")));
    }

    @Test
    @DisplayName("Should return forbidden for requests without authentication")
    void shouldReturnForbiddenForNoAuthentication() throws Exception {
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return 404 when getting ratings for non-existent movie")
    void shouldReturn404WhenGettingRatingsForNonExistentMovie() throws Exception {
        mockMvc.perform(get("/api/ratings/movie/99999")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }
}

