package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.service.RatingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RatingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RatingService ratingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/movies/{movieId}/ratings - Success")
    void addRating_ShouldReturnCreated_WhenValid() throws Exception {
        // Arrange
        Long movieId = 1L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        request.setStars(5);
        request.setComment("Great!");
        request.setUserName("User");

        RatingResponse response = new RatingResponse(100L, "User", 5, "Great!", LocalDateTime.now());

        when(ratingService.addRating(any(AddRatingRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/movies/{movieId}/ratings", movieId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100L))
                .andExpect(jsonPath("$.stars").value(5))
                .andExpect(jsonPath("$.comment").value("Great!"))
                .andExpect(jsonPath("$.userName").value("User"));
    }

    @Test
    @DisplayName("POST /api/movies/{movieId}/ratings - Movie Not Found")
    void addRating_ShouldReturn404_WhenMovieNotFound() throws Exception {
        Long movieId = 99L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        request.setStars(5);
        request.setUserName("User");

        when(ratingService.addRating(any(AddRatingRequest.class)))
                .thenThrow(new MovieNotFoundException(movieId));

        mockMvc.perform(post("/api/movies/{movieId}/ratings", movieId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST - Bad Request (Stars too low)")
    void addRating_ShouldReturn400_WhenStarsInvalid() throws Exception {
        Long movieId = 1L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        request.setStars(0); 
        request.setUserName("User");

        mockMvc.perform(post("/api/movies/{movieId}/ratings", movieId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST - Bad Request (Username blank)")
    void addRating_ShouldReturn400_WhenUserNameBlank() throws Exception {
        Long movieId = 1L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        request.setStars(5);
        request.setUserName(""); 

        mockMvc.perform(post("/api/movies/{movieId}/ratings", movieId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}