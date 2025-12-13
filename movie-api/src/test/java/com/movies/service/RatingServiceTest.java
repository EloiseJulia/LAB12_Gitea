package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.InvalidRatingException;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {
    
    @Mock
    private MovieRepository movieRepository;
    
    @Mock
    private RatingRepository ratingRepository;
    
    @InjectMocks
    private RatingService ratingService;
    
    private Movie testMovie;
    private AddRatingRequest testRequest;
    
    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Test Movie");
        
        testRequest = new AddRatingRequest();
        testRequest.setMovieId(1L);
        testRequest.setUserName("John Doe");
        testRequest.setStars(4);
        testRequest.setComment("Good movie");
    }
    
    @Test
    void addRating_ShouldCreateRating_WhenValidRequest() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> {
            Rating rating = invocation.getArgument(0);
            rating.setId(1L);
            rating.setCreatedAt(LocalDateTime.now());
            return rating;
        });
        
        // Act
        RatingResponse result = ratingService.addRating(testRequest);
        
        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getUserName());
        assertEquals(4, result.getStars());
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }
    
    @Test
    void addRating_ShouldThrowException_WhenMovieNotFound() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());
        testRequest.setMovieId(99L);
        
        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(testRequest);
        });
        
        verify(ratingRepository, never()).save(any(Rating.class));
    }
    
    @Test
    void addRating_ShouldThrowException_WhenStarsBelowMinimum() {
        // Arrange
        testRequest.setStars(0);
        
        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> {
            ratingService.addRating(testRequest);
        });
        
        verify(ratingRepository, never()).save(any(Rating.class));
    }
    
    @Test
    void addRating_ShouldThrowException_WhenStarsAboveMaximum() {
        // Arrange
        testRequest.setStars(6);
        
        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> {
            ratingService.addRating(testRequest);
        });
        
        verify(ratingRepository, never()).save(any(Rating.class));
    }
    
    @Test
    void getRatingsByMovieId_ShouldReturnRatings_WhenMovieExists() {
        // Arrange
        Rating rating = new Rating();
        rating.setId(1L);
        rating.setStars(5);
        rating.setUserName("Alice");
        rating.setCreatedAt(LocalDateTime.now());
        
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of(rating));
        
        // Act
        List<RatingResponse> ratings = ratingService.getRatingsByMovieId(1L);
        
        // Assert
        assertEquals(1, ratings.size());
        assertEquals("Alice", ratings.get(0).getUserName());
    }
    
    @Test
    void getRatingsByMovieId_ShouldThrowException_WhenMovieNotFound() {
        // Arrange
        when(movieRepository.existsById(99L)).thenReturn(false);
        
        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.getRatingsByMovieId(99L);
        });
    }
}