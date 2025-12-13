package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.entity.Movie;
import com.movies.entity.Rating;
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
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RatingControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private RatingRepository ratingRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private Movie testMovie;
    private Rating testRating;
    
    @BeforeEach
    void setUp() {
        // Clear database before each test
        ratingRepository.deleteAll();
        movieRepository.deleteAll();
        
        // Create test movie
        testMovie = new Movie();
        testMovie.setTitle("The Matrix");
        testMovie.setDirector("Wachowski Brothers");
        testMovie.setReleaseDate(LocalDate.of(1999, 3, 31));
        testMovie.setDescription("A computer hacker learns about the true nature of reality");
        testMovie = movieRepository.save(testMovie);
        
        // Create test rating
        testRating = new Rating();
        testRating.setMovie(testMovie);
        testRating.setScore(9);
        testRating.setComment("Excellent movie!");
        testRating.setReviewerName("John Doe");
        testRating = ratingRepository.save(testRating);
    }
    
    @Test
    void testCreateRating_Integration_ShouldPersistToDatabase() throws Exception {
        // Arrange
        Rating newRating = new Rating();
        newRating.setScore(8);
        newRating.setComment("Great movie");
        newRating.setReviewerName("Jane Smith");
        
        // Act & Assert
        mockMvc.perform(post("/api/movies/" + testMovie.getId() + "/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newRating)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.score").value(8))
                .andExpect(jsonPath("$.reviewerName").value("Jane Smith"));
        
        // Verify rating was persisted
        assert ratingRepository.findByMovieId(testMovie.getId()).size() == 2; // testRating + newRating
    }
    
    @Test
    void testGetRatingsByMovieId_Integration_ShouldReturnPersistedRatings() throws Exception {
        // Arrange - testRating already saved in setUp
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/" + testMovie.getId() + "/ratings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(testRating.getId()))
                .andExpect(jsonPath("$[0].score").value(9))
                .andExpect(jsonPath("$[0].reviewerName").value("John Doe"));
    }
    
    @Test
    void testCreateRating_WithInvalidScore_Integration_ShouldReturn400() throws Exception {
        // Arrange
        Rating invalidRating = new Rating();
        invalidRating.setScore(11); // Invalid: score must be <= 10
        invalidRating.setReviewerName("Test Reviewer");
        
        // Act & Assert
        mockMvc.perform(post("/api/movies/" + testMovie.getId() + "/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRating)))
                .andExpect(status().isBadRequest());
        
        // Verify rating was NOT persisted
        assert ratingRepository.findByMovieId(testMovie.getId()).size() == 1; // Only testRating
    }
}

