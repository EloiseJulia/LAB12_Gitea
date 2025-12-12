package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.RatingDTO;
import com.movies.service.RatingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RatingController.class)
class RatingControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private RatingService ratingService;
    
    @Test
    void getMovieRatings_ShouldReturnRatings() throws Exception {
        Long movieId = 1L;
        RatingDTO rating1 = RatingDTO.builder()
                .id(1L)
                .score(9)
                .comment("Great")
                .reviewerName("John")
                .movieId(movieId)
                .build();
        
        RatingDTO rating2 = RatingDTO.builder()
                .id(2L)
                .score(8)
                .comment("Good")
                .reviewerName("Jane")
                .movieId(movieId)
                .build();
        
        List<RatingDTO> ratings = Arrays.asList(rating1, rating2);
        when(ratingService.getRatingsByMovieId(movieId)).thenReturn(ratings);
        
        mockMvc.perform(get("/api/ratings/movie/{movieId}", movieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].reviewerName").value("John"))
                .andExpect(jsonPath("$.data[1].reviewerName").value("Jane"));
    }
    
    @Test
    void addRating_ShouldReturnCreated() throws Exception {
        Long movieId = 1L;
        RatingDTO request = RatingDTO.builder()
                .score(9)
                .comment("Excellent")
                .reviewerName("Alice")
                .build();
        
        RatingDTO response = RatingDTO.builder()
                .id(1L)
                .score(9)
                .comment("Excellent")
                .reviewerName("Alice")
                .movieId(movieId)
                .build();
        
        when(ratingService.addRatingToMovie(eq(movieId), any(RatingDTO.class)))
                .thenReturn(response);
        
        mockMvc.perform(post("/api/ratings/movie/{movieId}", movieId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.score").value(9))
                .andExpect(jsonPath("$.data.reviewerName").value("Alice"));
    }
    
    @Test
    void deleteRating_ShouldReturnNoContent() throws Exception {
        Long ratingId = 1L;
        doNothing().when(ratingService).deleteRating(ratingId);
        
        mockMvc.perform(delete("/api/ratings/{id}", ratingId))
                .andExpect(status().isNoContent());
        
        verify(ratingService).deleteRating(ratingId);
    }
}