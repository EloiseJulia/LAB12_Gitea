package com.movies.controller;

import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.service.RatingService;

@WebMvcTest(RatingController.class)
public class RatingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RatingService ratingService;

    private Movie createTestMovie() {
        Movie movie = new Movie("Test Movie", "Director", 2023, "Description");
        movie.setId(1L);
        return movie;
    }

    @Test
    void testGetAllRatings_Success_ReturnsOk() throws Exception {
        // Arrange
        Movie movie = createTestMovie();
        Rating rating1 = new Rating(9, "Great!", "Alice", movie);
        rating1.setId(1L);
        Rating rating2 = new Rating(8, "Good", "Bob", movie);
        rating2.setId(2L);
        
        when(ratingService.getRatingsByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));

        // Act & Assert
        mockMvc.perform(get("/api/movies/1/ratings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].score").value(9))
            .andExpect(jsonPath("$[1].score").value(8));
        
        verify(ratingService, times(1)).getRatingsByMovieId(1L);
    }

    @Test
    void testGetAllRatings_MovieNotFound_ReturnsNotFound() throws Exception {
        // Arrange
        when(ratingService.getRatingsByMovieId(99L))
            .thenThrow(new RuntimeException("Movie not found with id: 99"));

        // Act & Assert
        mockMvc.perform(get("/api/movies/99/ratings"))
            .andExpect(status().isNotFound());
        
        verify(ratingService, times(1)).getRatingsByMovieId(99L);
    }

    @Test
    void testGetRatingById_Found_ReturnsOk() throws Exception {
        // Arrange
        Movie movie = createTestMovie();
        Rating rating = new Rating(9, "Great!", "Alice", movie);
        rating.setId(1L);
        when(ratingService.getRatingById(1L)).thenReturn(Optional.of(rating));

        // Act & Assert
        mockMvc.perform(get("/api/movies/1/ratings/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.score").value(9))
            .andExpect(jsonPath("$.reviewerName").value("Alice"));
        
        verify(ratingService, times(1)).getRatingById(1L);
    }

    @Test
    void testGetRatingById_NotFound_ReturnsNotFound() throws Exception {
        // Arrange
        when(ratingService.getRatingById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/movies/1/ratings/99"))
            .andExpect(status().isNotFound());
        
        verify(ratingService, times(1)).getRatingById(99L);
    }

    @Test
    void testCreateRating_ValidInput_ReturnsCreated() throws Exception {
        // Arrange
        Movie movie = createTestMovie();
        Rating newRating = new Rating(9, "Great!", "Alice", null);
        Rating createdRating = new Rating(9, "Great!", "Alice", movie);
        createdRating.setId(1L);
        
        when(ratingService.createRating(eq(1L), any(Rating.class))).thenReturn(createdRating);

        // Act & Assert
        mockMvc.perform(post("/api/movies/1/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newRating)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.score").value(9))
            .andExpect(jsonPath("$.reviewerName").value("Alice"));
        
        verify(ratingService, times(1)).createRating(eq(1L), any(Rating.class));
    }

    @Test
    void testCreateRating_MovieNotFound_ReturnsNotFound() throws Exception {
        // Arrange
        Rating newRating = new Rating(9, "Great!", "Alice", null);
        when(ratingService.createRating(eq(99L), any(Rating.class)))
            .thenThrow(new RuntimeException("Movie not found with id: 99"));

        // Act & Assert
        mockMvc.perform(post("/api/movies/99/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newRating)))
            .andExpect(status().isNotFound());
        
        verify(ratingService, times(1)).createRating(eq(99L), any(Rating.class));
    }

    @Test
    void testCreateRating_InvalidScore_0_ReturnsBadRequest() throws Exception {
        // Arrange
        Rating invalidRating = new Rating(0, "Review", "Reviewer", null);

        // Act & Assert
        // Validation happens at Controller level via @Valid, service is never called
        mockMvc.perform(post("/api/movies/1/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRating)))
            .andExpect(status().isBadRequest());
        
        verify(ratingService, never()).createRating(eq(1L), any(Rating.class));
    }

    @Test
    void testCreateRating_InvalidScore_11_ReturnsBadRequest() throws Exception {
        // Arrange
        Rating invalidRating = new Rating(11, "Review", "Reviewer", null);

        // Act & Assert
        // Validation happens at Controller level via @Valid, service is never called
        mockMvc.perform(post("/api/movies/1/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRating)))
            .andExpect(status().isBadRequest());
        
        verify(ratingService, never()).createRating(eq(1L), any(Rating.class));
    }

    @Test
    void testCreateRating_ScoreBoundary_1_Success() throws Exception {
        // Arrange
        Movie movie = createTestMovie();
        Rating newRating = new Rating(1, "Lowest score", "Reviewer", null);
        Rating createdRating = new Rating(1, "Lowest score", "Reviewer", movie);
        createdRating.setId(1L);
        
        when(ratingService.createRating(eq(1L), any(Rating.class))).thenReturn(createdRating);

        // Act & Assert
        mockMvc.perform(post("/api/movies/1/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newRating)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.score").value(1));
        
        verify(ratingService, times(1)).createRating(eq(1L), any(Rating.class));
    }

    @Test
    void testCreateRating_ScoreBoundary_10_Success() throws Exception {
        // Arrange
        Movie movie = createTestMovie();
        Rating newRating = new Rating(10, "Highest score", "Reviewer", null);
        Rating createdRating = new Rating(10, "Highest score", "Reviewer", movie);
        createdRating.setId(1L);
        
        when(ratingService.createRating(eq(1L), any(Rating.class))).thenReturn(createdRating);

        // Act & Assert
        mockMvc.perform(post("/api/movies/1/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newRating)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.score").value(10));
        
        verify(ratingService, times(1)).createRating(eq(1L), any(Rating.class));
    }

    @Test
    void testCreateRating_NullReviewerName_ReturnsBadRequest() throws Exception {
        // Arrange
        Rating invalidRating = new Rating(8, "Review", null, null);

        // Act & Assert
        // Validation happens at Controller level via @Valid, service is never called
        mockMvc.perform(post("/api/movies/1/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRating)))
            .andExpect(status().isBadRequest());
        
        verify(ratingService, never()).createRating(eq(1L), any(Rating.class));
    }

    @Test
    void testCreateRating_EmptyReviewerName_ReturnsBadRequest() throws Exception {
        // Arrange
        Rating invalidRating = new Rating(8, "Review", "", null);

        // Act & Assert
        // Validation happens at Controller level via @Valid, service is never called
        mockMvc.perform(post("/api/movies/1/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRating)))
            .andExpect(status().isBadRequest());
        
        verify(ratingService, never()).createRating(eq(1L), any(Rating.class));
    }

    @Test
    void testUpdateRating_Success_ReturnsOk() throws Exception {
        // Arrange
        Movie movie = createTestMovie();
        Rating updatedRating = new Rating(7, "Updated", "Reviewer", movie);
        updatedRating.setId(1L);
        when(ratingService.updateRating(eq(1L), any(Rating.class))).thenReturn(updatedRating);

        // Act & Assert
        mockMvc.perform(put("/api/movies/1/ratings/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedRating)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.score").value(7));
        
        verify(ratingService, times(1)).updateRating(eq(1L), any(Rating.class));
    }

    @Test
    void testUpdateRating_NotFound_ReturnsNotFound() throws Exception {
        // Arrange
        Rating updatedRating = new Rating(7, "Updated", "Reviewer", null);
        when(ratingService.updateRating(eq(99L), any(Rating.class)))
            .thenThrow(new RuntimeException("Rating not found with id: 99"));

        // Act & Assert
        mockMvc.perform(put("/api/movies/1/ratings/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedRating)))
            .andExpect(status().isNotFound());
        
        verify(ratingService, times(1)).updateRating(eq(99L), any(Rating.class));
    }

    @Test
    void testUpdateRating_InvalidScore_ReturnsBadRequest() throws Exception {
        // Arrange
        Rating invalidRating = new Rating(15, "Review", "Reviewer", null);

        // Act & Assert
        // Validation happens at Controller level via @Valid, service is never called
        mockMvc.perform(put("/api/movies/1/ratings/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRating)))
            .andExpect(status().isBadRequest());
        
        verify(ratingService, never()).updateRating(eq(1L), any(Rating.class));
    }

    @Test
    void testDeleteRating_Success_ReturnsNoContent() throws Exception {
        // Arrange
        Movie movie = createTestMovie();
        Rating rating = new Rating(9, "Great!", "Alice", movie);
        rating.setId(1L);
        when(ratingService.getRatingById(1L)).thenReturn(Optional.of(rating));
        doNothing().when(ratingService).deleteRating(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/movies/1/ratings/1"))
            .andExpect(status().isNoContent());
        
        verify(ratingService, times(1)).getRatingById(1L);
        verify(ratingService, times(1)).deleteRating(1L);
    }

    @Test
    void testDeleteRating_NotFound_ReturnsNotFound() throws Exception {
        // Arrange
        // When rating doesn't exist, getRatingById returns empty, which throws RuntimeException
        when(ratingService.getRatingById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(delete("/api/movies/1/ratings/99"))
            .andExpect(status().isNotFound());
        
        verify(ratingService, times(1)).getRatingById(99L);
        verify(ratingService, never()).deleteRating(anyLong());
    }

    @Test
    void testGetAverageRating_Success_ReturnsOk() throws Exception {
        // Arrange
        when(ratingService.getAverageRatingForMovie(1L)).thenReturn(8.5);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1/ratings/average"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value(8.5));
        
        verify(ratingService, times(1)).getAverageRatingForMovie(1L);
    }

    @Test
    void testGetAverageRating_MovieNotFound_ReturnsNotFound() throws Exception {
        // Arrange
        when(ratingService.getAverageRatingForMovie(99L))
            .thenThrow(new RuntimeException("Movie not found with id: 99"));

        // Act & Assert
        mockMvc.perform(get("/api/movies/99/ratings/average"))
            .andExpect(status().isNotFound());
        
        verify(ratingService, times(1)).getAverageRatingForMovie(99L);
    }

    @Test
    void testGetRatingCount_Success_ReturnsOk() throws Exception {
        // Arrange
        when(ratingService.getRatingCountForMovie(1L)).thenReturn(5L);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1/ratings/count"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value(5));
        
        verify(ratingService, times(1)).getRatingCountForMovie(1L);
    }
}

