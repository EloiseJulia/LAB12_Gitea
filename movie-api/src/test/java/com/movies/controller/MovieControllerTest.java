package com.movies.controller;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Use @SpringBootTest for full Integration Tests as required
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @BeforeEach
    void setUp() {
        // Clean database before each test to ensure independence
        ratingRepository.deleteAll();
        movieRepository.deleteAll();

        // Seed test data
        movieRepository.save(new Movie("Inception", "Nolan", 2010, "Sci-Fi"));
        movieRepository.save(new Movie("Amelie", "Jeunet", 2001, "Romance"));
    }

    @Test
    void getAllMovies_shouldReturnListOfMovies() throws Exception {
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].title", containsInAnyOrder("Inception", "Amelie")));
    }

    @Test
    void getMovieById_shouldReturnMovieWhenExists() throws Exception {
        // Given: a movie in the database
        Movie movie = movieRepository.save(new Movie("Test Movie", "Director", 2020, "Action"));

        // When & Then: requesting the movie by ID should return it
        mockMvc.perform(get("/api/movies/" + movie.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Movie"))
                .andExpect(jsonPath("$.director").value("Director"));
    }

    @Test
    void getMovieById_shouldReturnNotFoundWhenNotExists() throws Exception {
        // When & Then: requesting a non-existent movie should return 404
        mockMvc.perform(get("/api/movies/999"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void addRating_shouldReturnBadRequestWhenValidationFails() throws Exception {
        // When & Then: sending invalid rating data should return 400
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"movieId\": 1, \"userName\": \"A\", \"stars\": 6, \"comment\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }
}