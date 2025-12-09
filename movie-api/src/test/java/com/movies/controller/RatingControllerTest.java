package com.movies.controller;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.service.RatingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class RatingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RatingService ratingService;

    @Test
    void addRating_WithValidRequest_ShouldReturnCreated() throws Exception {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("John");
        request.setStars(5);
        request.setComment("Great movie!");

        RatingResponse response = new RatingResponse(
                1L, "John", 5, "Great movie!", LocalDateTime.now());

        when(ratingService.addRating(any(AddRatingRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userName").value("John"))
                .andExpect(jsonPath("$.stars").value(5))
                .andExpect(jsonPath("$.comment").value("Great movie!"));
    }

    @Test
    void addRating_WithInvalidRequest_ShouldReturnBadRequest() throws Exception {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName(""); // Invalid: empty username
        request.setStars(6); // Invalid: stars > 5

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getRatingsByMovie_WithValidMovie_ShouldReturnRatings() throws Exception {
        // Arrange
        RatingResponse rating1 = new RatingResponse(1L, "Alice", 5, "Great", LocalDateTime.now());
        RatingResponse rating2 = new RatingResponse(2L, "Bob", 4, "Good", LocalDateTime.now());

        List<RatingResponse> ratings = Arrays.asList(rating1, rating2);

        when(ratingService.getRatingsByMovieId(1L)).thenReturn(ratings);

        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].userName").value("Alice"))
                .andExpect(jsonPath("$[1].userName").value("Bob"));
    }

    @Test
    void getRatingsByMovie_WithNonExistentMovie_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(ratingService.getRatingsByMovieId(999L))
                .thenThrow(new com.movies.exception.MovieNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/999"))
                .andExpect(status().isNotFound());
    }
}