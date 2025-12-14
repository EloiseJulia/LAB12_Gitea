package com.movies.movieproject.exception;

import com.movies.movieproject.dto.AddRatingRequest;
import com.movies.movieproject.model.Movie;
import com.movies.movieproject.repository.MovieRepository;
import com.movies.movieproject.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Exception Handling Integration Tests")
class ExceptionHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        ratingRepository.deleteAll();
        movieRepository.deleteAll();
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent movie")
    void testMovieNotFoundOnGet() throws Exception {
        mockMvc.perform(get("/api/movies/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Movie with id 999 not found")));
    }

    @Test
    @DisplayName("Should return 404 when adding rating to non-existent movie")
    void testMovieNotFoundOnAddRating() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(999L);
        request.setUserName("TestUser");
        request.setStars(5);
        request.setComment("Test comment");

        mockMvc.perform(post("/api/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Movie with id 999 not found")));
    }

    @Test
    @DisplayName("Should return 400 when adding rating with invalid stars (too low)")
    void testInvalidRatingTooLow() throws Exception {
        Movie movie = new Movie();
        movie.setTitle("Test Movie");
        movie.setDirector("Test Director");
        movie.setReleaseYear(2020);
        movie.setGenre("Test");
        movie.setCreatedAt(LocalDateTime.now());
        movie.setUpdatedAt(LocalDateTime.now());
        movie = movieRepository.save(movie);

        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movie.getId());
        request.setUserName("TestUser");
        request.setStars(0);
        request.setComment("Test comment");

        mockMvc.perform(post("/api/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Should return 400 when adding rating with invalid stars (too high)")
    void testInvalidRatingTooHigh() throws Exception {
        Movie movie = new Movie();
        movie.setTitle("Test Movie");
        movie.setDirector("Test Director");
        movie.setReleaseYear(2020);
        movie.setGenre("Test");
        movie.setCreatedAt(LocalDateTime.now());
        movie.setUpdatedAt(LocalDateTime.now());
        movie = movieRepository.save(movie);

        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movie.getId());
        request.setUserName("TestUser");
        request.setStars(6);
        request.setComment("Test comment");

        mockMvc.perform(post("/api/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Should return 404 when getting ratings for non-existent movie")
    void testGetRatingsMovieNotFound() throws Exception {
        mockMvc.perform(get("/api/ratings/movie/{movieId}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Movie with id 999 not found")));
    }
}