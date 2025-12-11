package com.movies.service;

import com.movies.exception.InvalidRatingException;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {
    
    @Mock
    private RatingRepository ratingRepository;
    
    @Mock
    private MovieService movieService;
    
    @InjectMocks
    private RatingService ratingService;
    
    private Movie movie;
    private Rating rating1;
    private Rating rating2;
    
    @BeforeEach
    void setUp() {
        movie = new Movie("Inception", "Christopher Nolan", 2010);
        movie.setId(1L);
        
        rating1 = new Rating(movie, "John Doe", 9, "Great movie!");
        rating1.setId(1L);
        
        rating2 = new Rating(movie, "Jane Smith", 8, "Good visuals");
        rating2.setId(2L);
    }
    
    @Test
    void testAddRating_Success() {
        // Arrange
        Rating newRating = new Rating(null, "Alice", 10, "Masterpiece");
        when(movieService.getMovieById(1L)).thenReturn(movie);
        when(ratingRepository.save(any(Rating.class))).thenReturn(newRating);
        
        // Act
        Rating result = ratingService.addRating(1L, newRating);
        
        // Assert
        assertNotNull(result);
        assertEquals("Alice", result.getReviewerName());
        assertEquals(10, result.getScore());
        verify(movieService, times(1)).getMovieById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }
    
    @Test
    void testAddRating_InvalidScoreTooLow() {
        // Arrange
        Rating invalidRating = new Rating(null, "Bob", 0, "Bad");
        
        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> {
            ratingService.addRating(1L, invalidRating);
        });
        verify(ratingRepository, never()).save(any(Rating.class));
    }
    
    @Test
    void testAddRating_InvalidScoreTooHigh() {
        // Arrange
        Rating invalidRating = new Rating(null, "Bob", 11, "Too high");
        
        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> {
            ratingService.addRating(1L, invalidRating);
        });
        verify(ratingRepository, never()).save(any(Rating.class));
    }
    
    @Test
    void testAddRating_EmptyReviewerName() {
        // Arrange
        Rating invalidRating = new Rating(null, "", 5, "No name");
        
        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> {
            ratingService.addRating(1L, invalidRating);
        });
        verify(ratingRepository, never()).save(any(Rating.class));
    }
    
    @Test
    void testGetRatingsForMovie_Success() {
        // Arrange
        List<Rating> ratings = Arrays.asList(rating1, rating2);
        when(movieService.getMovieById(1L)).thenReturn(movie);
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);
        
        // Act
        List<Rating> result = ratingService.getRatingsForMovie(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(movieService, times(1)).getMovieById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }
    
    @Test
    void testGetRatingsByReviewer_Success() {
        // Arrange
        List<Rating> ratings = Arrays.asList(rating1);
        when(ratingRepository.findByReviewerName("John Doe")).thenReturn(ratings);
        
        // Act
        List<Rating> result = ratingService.getRatingsByReviewer("John Doe");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getReviewerName());
        verify(ratingRepository, times(1)).findByReviewerName("John Doe");
    }
    
    @Test
    void testGetRatingsByReviewer_EmptyName() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ratingService.getRatingsByReviewer("");
        });
        verify(ratingRepository, never()).findByReviewerName(anyString());
    }
    
    @Test
    void testUpdateRating_Success() {
        // Arrange
        Rating updateDetails = new Rating();
        updateDetails.setScore(10);
        updateDetails.setComment("Updated comment");
        
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating1);
        
        // Act
        Rating result = ratingService.updateRating(1L, updateDetails);
        
        // Assert
        assertNotNull(result);
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(rating1);
    }
    
    @Test
    void testUpdateRating_InvalidScore() {
        // Arrange
        Rating updateDetails = new Rating();
        updateDetails.setScore(11); // Invalid
        
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));
        
        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> {
            ratingService.updateRating(1L, updateDetails);
        });
        verify(ratingRepository, never()).save(any(Rating.class));
    }
    
    @Test
    void testUpdateRating_NotFound() {
        // Arrange
        Rating updateDetails = new Rating();
        updateDetails.setScore(8);
        
        when(ratingRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ratingService.updateRating(999L, updateDetails);
        });
        verify(ratingRepository, never()).save(any(Rating.class));
    }
    
    @Test
    void testDeleteRating_Success() {
        // Arrange
        when(ratingRepository.existsById(1L)).thenReturn(true);
        doNothing().when(ratingRepository).deleteById(1L);
        
        // Act
        ratingService.deleteRating(1L);
        
        // Assert
        verify(ratingRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).deleteById(1L);
    }
    
    @Test
    void testDeleteRating_NotFound() {
        // Arrange
        when(ratingRepository.existsById(999L)).thenReturn(false);
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ratingService.deleteRating(999L);
        });
        verify(ratingRepository, never()).deleteById(anyLong());
    }
}