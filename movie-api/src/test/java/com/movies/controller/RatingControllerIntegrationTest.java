package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.model.Movie;
import com.movies.model.Rating;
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

    @BeforeEach
    void setUp() {
        ratingRepository.deleteAll();
        movieRepository.deleteAll();

        testMovie = new Movie();
        testMovie.setTitle("The Matrix");
        testMovie.setDirector("Wachowski Brothers");
        testMovie.setReleaseDate(LocalDate.of(1999, 3, 31));
        testMovie.setDuration(136);
        testMovie = movieRepository.save(testMovie);
    }

    @Test
    void testCreateRating_WithValidData_ShouldCreateRating() throws Exception {
        // Arrange
        Rating newRating = new Rating();
        newRating.setScore(9);
        newRating.setComment("Excellent movie!");

        // Act & Assert
        mockMvc.perform(post("/api/movies/{movieId}/ratings", testMovie.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newRating)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(9))
                .andExpect(jsonPath("$.comment").value("Excellent movie!"));
    }

    @Test
    void testCreateRating_WithInvalidScore_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Rating invalidRating = new Rating();
        invalidRating.setScore(15); // Score out of range

        // Act & Assert
        mockMvc.perform(post("/api/movies/{movieId}/ratings", testMovie.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRating)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetRatingsByMovieId_ShouldReturnRatings() throws Exception {
        // Arrange
        Rating rating = new Rating();
        rating.setMovie(testMovie);
        rating.setScore(8);
        rating.setComment("Great film");
        ratingRepository.save(rating);

        // Act & Assert
        mockMvc.perform(get("/api/movies/{movieId}/ratings", testMovie.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].score").value(8))
                .andExpect(jsonPath("$[0].comment").value("Great film"));
    }

    @Test
    void testGetRatingsByMovieId_WhenMovieDoesNotExist_ShouldReturnNotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/{movieId}/ratings", 999L))
                .andExpect(status().isNotFound());
    }
}

