package com.movie.movie-api.service;

import com.movie.movie-api.model.Movie;
import com.movie.movie-api.model.Rating;
import com.movie.movie-api.exception.BadRequestException;
import com.movie.movie-api.exception.ResourceNotFoundException;
import com.movie.movie-api.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Rating Service Tests")
public class RatingServiceTest {
    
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
        // Create test movie
        movie = new Movie();
        movie.setId(1L);
        movie.setTitle("Test Movie");
        movie.setDirector("Test Director");
        movie.setReleaseYear(2024);
        
        // Create test ratings
        rating1 = new Rating();
        rating1.setId(1L);
        rating1.setReviewer("John Doe");
        rating1.setScore(5);
        rating1.setComment("Excellent movie!");
        rating1.setMovie(movie);
        
        rating2 = new Rating();
        rating2.setId(2L);
        rating2.setReviewer("Jane Smith");
        rating2.setScore(3);
        rating2.setComment("Good but not great");
        rating2.setMovie(movie);
    }
    
    @Test
    @DisplayName("Should return rating when valid id is given")
    void testGetRatingById_Success() {
        // Arrange
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));
        
        // Act
        Rating result = ratingService.getRatingById(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Doe", result.getReviewer());
        assertEquals(5, result.getScore());
        verify(ratingRepository, times(1)).findById(1L);
    }
    
    @Test
    @DisplayName("Should throw exception when rating not found")
    void testGetRatingById_NotFound() {
        // Arrange
        when(ratingRepository.findById(99L)).thenReturn(Optional.empty());
        
        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> ratingService.getRatingById(99L)
        );
        
        assertEquals("Rating not found with id: '99'", exception.getMessage());
        verify(ratingRepository, times(1)).findById(99L);
    }
    
    @Test
    @DisplayName("Should create rating with valid score")
    void testCreateRating_ValidScore() {
        // Arrange
        Rating newRating = new Rating();
        newRating.setReviewer("New Reviewer");
        newRating.setScore(4);
        newRating.setComment("Pretty good");
        
        when(movieService.getMovieById(1L)).thenReturn(movie);
        when(ratingRepository.save(any(Rating.class))).thenReturn(newRating);
        
        // Act
        Rating result = ratingService.createRating(1L, newRating);
        
        // Assert
        assertNotNull(result);
        assertEquals("New Reviewer", result.getReviewer());
        assertEquals(4, result.getScore());
        assertEquals(movie, result.getMovie());
        verify(movieService, times(1)).getMovieById(1L);
        verify(ratingRepository, times(1)).save(newRating);
    }
    
    @Test
    @DisplayName("Should throw exception when score is less than 1")
    void testCreateRating_ScoreTooLow() {
        // Arrange
        Rating invalidRating = new Rating();
        invalidRating.setReviewer("Reviewer");
        invalidRating.setScore(0); // Invalid score
        
        // Act & Assert
        BadRequestException exception = assertThrows(
            BadRequestException.class,
            () -> ratingService.createRating(1L, invalidRating)
        );
        
        assertEquals("Score must be between 1 and 5", exception.getMessage());
        verify(movieService, never()).getMovieById(any());
        verify(ratingRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should throw exception when score is greater than 5")
    void testCreateRating_ScoreTooHigh() {
        // Arrange
        Rating invalidRating = new Rating();
        invalidRating.setReviewer("Reviewer");
        invalidRating.setScore(6); // Invalid score
        
        // Act & Assert
        BadRequestException exception = assertThrows(
            BadRequestException.class,
            () -> ratingService.createRating(1L, invalidRating)
        );
        
        assertEquals("Score must be between 1 and 5", exception.getMessage());
        verify(movieService, never()).getMovieById(any());
        verify(ratingRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should update rating with valid data")
    void testUpdateRating() {
        // Arrange
        Rating updatedDetails = new Rating();
        updatedDetails.setScore(4);
        updatedDetails.setReviewer("Updated Reviewer");
        updatedDetails.setComment("Updated comment");
        
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating1);
        
        // Act
        Rating result = ratingService.updateRating(1L, updatedDetails);
        
        // Assert
        assertNotNull(result);
        assertEquals(4, result.getScore());
        assertEquals("Updated Reviewer", result.getReviewer());
        assertEquals("Updated comment", result.getComment());
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(rating1);
    }
    
    @Test
    @DisplayName("Should delete rating when exists")
    void testDeleteRating() {
        // Arrange
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));
        doNothing().when(ratingRepository).delete(rating1);
        
        // Act
        ratingService.deleteRating(1L);
        
        // Assert
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).delete(rating1);
    }
    
    @Test
    @DisplayName("Should return ratings for a movie")
    void testGetRatingsByMovieId() {
        // Arrange
        List<Rating> ratings = Arrays.asList(rating1, rating2);
        when(movieService.getMovieById(1L)).thenReturn(movie);
        when(ratingRepository.findByMovie(movie)).thenReturn(ratings);
        
        // Act
        List<Rating> result = ratingService.getRatingsByMovieId(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(movieService, times(1)).getMovieById(1L);
        verify(ratingRepository, times(1)).findByMovie(movie);
    }
    
    @Test
    @DisplayName("Should calculate average rating correctly")
    void testGetAverageRatingForMovie() {
        // Arrange
        List<Rating> ratings = Arrays.asList(rating1, rating2);
        when(movieService.getMovieById(1L)).thenReturn(movie);
        when(ratingRepository.findByMovie(movie)).thenReturn(ratings);
        
        // Act
        Double average = ratingService.getAverageRatingForMovie(1L);
        
        // Assert
        assertEquals(4.0, average); // (5 + 3) / 2 = 4.0
        verify(movieService, times(1)).getMovieById(1L);
        verify(ratingRepository, times(1)).findByMovie(movie);
    }
    
    @Test
    @DisplayName("Should return 0.0 when no ratings exist")
    void testGetAverageRatingForMovie_NoRatings() {
        // Arrange
        List<Rating> emptyRatings = Arrays.asList();
        when(movieService.getMovieById(1L)).thenReturn(movie);
        when(ratingRepository.findByMovie(movie)).thenReturn(emptyRatings);
        
        // Act
        Double average = ratingService.getAverageRatingForMovie(1L);
        
        // Assert
        assertEquals(0.0, average);
        verify(movieService, times(1)).getMovieById(1L);
        verify(ratingRepository, times(1)).findByMovie(movie