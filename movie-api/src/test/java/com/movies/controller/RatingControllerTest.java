package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.model.Rating;
import com.movies.service.RatingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.hamcrest.Matchers.is;

@WebMvcTest(RatingController.class)
class RatingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RatingService ratingService;

    private Rating rating;

    @BeforeEach
    void setUp() {
        rating = Rating.builder()
                .id(1L)
                .score(9)
                .comment("Mind-blowing!")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void getRatingById_WithValidId_ShouldReturnRating() throws Exception {
        // Arrange
        when(ratingService.getRatingById(1L)).thenReturn(rating);

        // Act & Assert
        mockMvc.perform(get("/api/ratings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.score", is(9)))
                .andExpect(jsonPath("$.comment", is("Mind-blowing!")));

        verify(ratingService, times(1)).getRatingById(1L);
    }

    @Test
    void getRatingById_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(ratingService.getRatingById(99L))
                .thenThrow(new com.movies.exception.ResourceNotFoundException("Rating not found with id: 99"));

        // Act & Assert
        mockMvc.perform(get("/api/ratings/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("Rating not found with id: 99")));

        verify(ratingService, times(1)).getRatingById(99L);
    }

    @Test
    void updateRating_WithValidData_ShouldReturnUpdatedRating() throws Exception {
        // Arrange
        Rating updatedRating = Rating.builder()
                .score(10)
                .comment("Updated comment")
                .build();

        Rating savedRating = Rating.builder()
                .id(1L)
                .score(10)
                .comment("Updated comment")
                .build();

        when(ratingService.updateRating(eq(1L), any(Rating.class))).thenReturn(savedRating);

        // Act & Assert
        mockMvc.perform(put("/api/ratings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedRating)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.score", is(10)))
                .andExpect(jsonPath("$.comment", is("Updated comment")));

        verify(ratingService, times(1)).updateRating(eq(1L), any(Rating.class));
    }

    @Test
    void updateRating_WithInvalidScore_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Rating invalidRating = Rating.builder()
                .score(0)  // Score < 1 should fail validation
                .comment("Too low score")
                .build();

        // Act & Assert
        mockMvc.perform(put("/api/ratings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRating)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.score", is("Score must be at least 1")));

        verify(ratingService, never()).updateRating(anyLong(), any());
    }

    @Test
    void deleteRating_WithValidId_ShouldReturnNoContent() throws Exception {
        // Arrange
        doNothing().when(ratingService).deleteRating(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/ratings/1"))
                .andExpect(status().isNoContent());

        verify(ratingService, times(1)).deleteRating(1L);
    }
}
