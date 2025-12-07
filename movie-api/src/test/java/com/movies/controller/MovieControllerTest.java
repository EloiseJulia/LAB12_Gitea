package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.AddRatingRequest;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@DisplayName("MovieController Integration Tests")
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RatingRepository ratingRepository;

    private Movie testMovie;

    @BeforeEach
    void setUp() {
        ratingRepository.deleteAll();
        movieRepository.deleteAll();
        
        testMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovie = movieRepository.save(testMovie);
    }

    @Test
    @DisplayName("GET /api/movies should return 200 and list of movies")
    void getAllMovies_Returns200() throws Exception {
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Inception")))
                .andExpect(jsonPath("$[0].director", is("Christopher Nolan")));
    }

    @Test
    @DisplayName("GET /api/movies/{id} should return 200 when movie exists")
    void getMovieById_Returns200_WhenExists() throws Exception {
        mockMvc.perform(get("/api/movies/" + testMovie.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title", is("Inception")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")))
                .andExpect(jsonPath("$.releaseYear", is(2010)))
                .andExpect(jsonPath("$.genre", is("Sci-Fi")));
    }

    @Test
    @DisplayName("GET /api/movies/{id} should return 404 when movie does not exist")
    void getMovieById_Returns404_WhenNotFound() throws Exception {
        mockMvc.perform(get("/api/movies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("not found")));
    }

    @Test
    @DisplayName("GET /api/movies/{id}/average should return 200 with null when no ratings")
    void getAverageRating_Returns200_WithNull_WhenNoRatings() throws Exception {
        mockMvc.perform(get("/api/movies/" + testMovie.getId() + "/average"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("POST /api/ratings with invalid data should return 400")
    void addRating_Returns400_WithInvalidData() throws Exception {
        AddRatingRequest invalidRequest = new AddRatingRequest(testMovie.getId(), "", 10, "Comment");
        
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("POST /api/ratings with valid data should return 201")
    void addRating_Returns201_WithValidData() throws Exception {
        AddRatingRequest validRequest = new AddRatingRequest(testMovie.getId(), "TestUser", 5, "Great movie!");
        
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userName", is("TestUser")))
                .andExpect(jsonPath("$.stars", is(5)))
                .andExpect(jsonPath("$.comment", is("Great movie!")));
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("POST /api/ratings for non-existent movie should return 404")
    void addRating_Returns404_WhenMovieNotFound() throws Exception {
        AddRatingRequest request = new AddRatingRequest(999L, "TestUser", 5, "Great!");
        
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("not found")));
    }

    @Test
    @DisplayName("GET /api/ratings/movie/{movieId} should return 404 when movie does not exist")
    void getRatingsByMovie_Returns404_WhenMovieNotFound() throws Exception {
        mockMvc.perform(get("/api/ratings/movie/999"))
                .andExpect(status().isNotFound());
    }
}
