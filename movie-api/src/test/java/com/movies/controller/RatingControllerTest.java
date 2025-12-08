package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.service.RatingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RatingController.class)
public class RatingControllerTest {

    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private RatingService ratingService;
    
    private ObjectMapper objectMapper;
    
    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
    }
    
    @Test
    void addRating_shouldCreateNewRating() throws Exception {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("John");
        request.setStars(5);
        request.setComment("Great movie!");
        
        RatingResponse response = new RatingResponse(1L, "John", 5, "Great movie!", LocalDateTime.now());
        
        when(ratingService.addRating(any(AddRatingRequest.class))).thenReturn(response);
        
        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userName").value("John"));
    }
    
    @Test
    void getRatingsByMovie_shouldReturnListOfRatings() throws Exception {
        // Arrange
        RatingResponse rating1 = new RatingResponse(1L, "John", 5, "Great movie!", LocalDateTime.now());
        RatingResponse rating2 = new RatingResponse(2L, "Jane", 4, "Very good", LocalDateTime.now());
        
        when(ratingService.getRatingsByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));
        
        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userName").value("John"));
    }
}