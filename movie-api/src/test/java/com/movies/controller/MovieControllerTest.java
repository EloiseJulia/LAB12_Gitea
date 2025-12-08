package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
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
 * Integration tests for MovieController.
 * Uses @SpringBootTest to load full application context.
 */
@SpringBootTest
@AutoConfigureMockMvc
@SuppressWarnings("null")
class MovieControllerTest {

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
        savedMovie = movieRepository.save(new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));
        movieRepository.save(new Movie("The Matrix", "Wachowski", 1999, "Sci-Fi"));

        // Register and login to get auth token
        RegisterRequest registerRequest = new RegisterRequest("testuser", "password123", "test@example.com");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk());

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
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
    @DisplayName("Should return all movies with valid authentication")
    void getAllMovies_ShouldReturnAllMoviesWithAuth() throws Exception {
        mockMvc.perform(get("/api/movies")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").exists())
                .andExpect(jsonPath("$[0].director").exists());
    }

    @Test
    @DisplayName("Should return 403 when accessing movies without authentication")
    void getAllMovies_ShouldReturn403WithoutAuth() throws Exception {
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should return movie by ID with valid authentication")
    void getMovieById_ShouldReturnMovieWithAuth() throws Exception {
        mockMvc.perform(get("/api/movies/" + savedMovie.getId())
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title", is("Inception")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")))
                .andExpect(jsonPath("$.releaseYear", is(2010)))
                .andExpect(jsonPath("$.genre", is("Sci-Fi")));
    }

    @Test
    @DisplayName("Should return 404 when movie ID does not exist")
    void getMovieById_ShouldReturn404WhenNotFound() throws Exception {
        mockMvc.perform(get("/api/movies/99999")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("99999")));
    }

    @Test
    @DisplayName("Should return average rating for movie")
    void getAverageRating_ShouldReturnNullWhenNoRatings() throws Exception {
        mockMvc.perform(get("/api/movies/" + savedMovie.getId() + "/average")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should return 403 when non-admin tries to delete movie")
    void deleteMovie_ShouldReturn403ForNonAdmin() throws Exception {
        mockMvc.perform(delete("/api/movies/" + savedMovie.getId())
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isForbidden());
    }
}

