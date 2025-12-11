package com.movies.service;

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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    private Movie movie;
    private Rating rating1;
    private Rating rating2;

    @BeforeEach
    void setUp() {
        movie = new Movie("Inception", "Christopher Nolan", 2010, "Description");
        movie.setId(1L);
        
        rating1 = new Rating(9, "Amazing movie with great visuals!", "Alice", movie);
        rating1.setId(1L);
        
        rating2 = new Rating(8, "Good storyline but confusing at times.", "Bob", movie);
        rating2.setId(2L);
    }

    @Test
    void testGetAllRatings_Success() {
        // Arrange
        List<Rating> ratings = Arrays.asList(rating1, rating2);
        when(ratingRepository.findAll()).thenReturn(ratings);

        // Act
        List<Rating> result = ratingService.getAllRatings();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Alice", result.get(0).getReviewerName());
        assertEquals("Bob", result.get(1).getReviewerName());
        verify(ratingRepository, times(1)).findAll();
    }

    @Test
    void testGetRatingById_Found() {
        // Arrange
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));

        // Act
        Optional<Rating> result = ratingService.getRatingById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(9, result.get().getScore());
        assertEquals("Alice", result.get().getReviewerName());
        verify(ratingRepository, times(1)).findById(1L);
    }

    @Test
    void testGetRatingById_NotFound() {
        // Arrange
        when(ratingRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        Optional<Rating> result = ratingService.getRatingById(99L);

        // Assert
        assertFalse(result.isPresent());
        verify(ratingRepository, times(1)).findById(99L);
    }

    @Test
    void testCreateRating_Success() {
        // Arrange
        Rating newRating = new Rating(10, "Perfect movie!", "Charlie", null);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> {
            Rating r = invocation.getArgument(0);
            r.setId(3L);
            return r;
        });

        // Act
        Rating result = ratingService.createRating(1L, newRating);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(movie, result.getMovie());
        assertEquals("Charlie", result.getReviewerName());
        assertEquals(10, result.getScore());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(newRating);
    }

    @Test
    void testCreateRating_MovieNotFound_ThrowsException() {
        // Arrange
        Rating newRating = new Rating(10, "Perfect!", "Charlie", null);
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> ratingService.createRating(99L, newRating));
        assertEquals("Movie not found with id: 99", exception.getMessage());
        verify(movieRepository, times(1)).findById(99L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testCreateRating_InvalidScore_ThrowsException() {
        // Arrange
        Rating invalidRating = new Rating(15, "Too high score", "Charlie", null);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.createRating(1L, invalidRating));
        assertEquals("Rating score must be between 1 and 10", exception.getMessage());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testCreateRating_ScoreBoundary_0_ThrowsException() {
        // Arrange
        Rating invalidRating = new Rating(0, "Too low score", "Charlie", null);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.createRating(1L, invalidRating));
        assertEquals("Rating score must be between 1 and 10", exception.getMessage());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testCreateRating_ScoreBoundary_1_Success() {
        // Arrange
        Rating validRating = new Rating(1, "Lowest valid score", "Charlie", null);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> {
            Rating r = invocation.getArgument(0);
            r.setId(3L);
            return r;
        });

        // Act
        Rating result = ratingService.createRating(1L, validRating);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getScore());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(validRating);
    }

    @Test
    void testCreateRating_ScoreBoundary_10_Success() {
        // Arrange
        Rating validRating = new Rating(10, "Highest valid score", "Charlie", null);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> {
            Rating r = invocation.getArgument(0);
            r.setId(3L);
            return r;
        });

        // Act
        Rating result = ratingService.createRating(1L, validRating);

        // Assert
        assertNotNull(result);
        assertEquals(10, result.getScore());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(validRating);
    }

    @Test
    void testCreateRating_ScoreBoundary_11_ThrowsException() {
        // Arrange
        Rating invalidRating = new Rating(11, "Too high score", "Charlie", null);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.createRating(1L, invalidRating));
        assertEquals("Rating score must be between 1 and 10", exception.getMessage());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testCreateRating_NullScore_ThrowsException() {
        // Arrange
        Rating invalidRating = new Rating(null, "Review", "Charlie", null);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.createRating(1L, invalidRating));
        assertEquals("Rating score is required", exception.getMessage());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testCreateRating_NullReviewerName_ThrowsException() {
        // Arrange
        Rating invalidRating = new Rating(8, "Review", null, null);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.createRating(1L, invalidRating));
        assertEquals("Reviewer name is required", exception.getMessage());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testCreateRating_EmptyReviewerName_ThrowsException() {
        // Arrange
        Rating invalidRating = new Rating(8, "Review", "", null);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.createRating(1L, invalidRating));
        assertEquals("Reviewer name is required", exception.getMessage());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testCreateRating_WhitespaceReviewerName_ThrowsException() {
        // Arrange
        Rating invalidRating = new Rating(8, "Review", "   ", null);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.createRating(1L, invalidRating));
        assertEquals("Reviewer name is required", exception.getMessage());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testUpdateRating_Success() {
        // Arrange
        Rating updatedDetails = new Rating(7, "Good but not great", "Alice Updated", null);
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating1);

        // Act
        Rating result = ratingService.updateRating(1L, updatedDetails);

        // Assert
        assertNotNull(result);
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(rating1);
    }

    @Test
    void testUpdateRating_NotFound_ThrowsException() {
        // Arrange
        Rating updatedDetails = new Rating(7, "Updated", "Reviewer", null);
        when(ratingRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> ratingService.updateRating(99L, updatedDetails));
        assertEquals("Rating not found with id: 99", exception.getMessage());
        verify(ratingRepository, times(1)).findById(99L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testDeleteRating_Success() {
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
    void testDeleteRating_NotFound_ThrowsException() {
        // Arrange
        when(ratingRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> ratingService.deleteRating(99L));
        assertEquals("Rating not found with id: 99", exception.getMessage());
        verify(ratingRepository, times(1)).findById(99L);
        verify(ratingRepository, never()).delete(any());
    }

    @Test
    void testGetRatingsByMovieId_Success() {
        // Arrange
        List<Rating> ratings = Arrays.asList(rating1, rating2);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        // Act
        List<Rating> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertEquals(2, result.size());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    void testGetRatingsByMovieId_MovieNotFound_ThrowsException() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> ratingService.getRatingsByMovieId(99L));
        assertEquals("Movie not found with id: 99", exception.getMessage());
        verify(movieRepository, times(1)).findById(99L);
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }

    @Test
    void testGetRatingsByReviewer_Success() {
        // Arrange
        List<Rating> ratings = Arrays.asList(rating1);
        when(ratingRepository.findByReviewerName("Alice")).thenReturn(ratings);

        // Act
        List<Rating> result = ratingService.getRatingsByReviewer("Alice");

        // Assert
        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).getReviewerName());
        verify(ratingRepository, times(1)).findByReviewerName("Alice");
    }

    @Test
    void testGetAverageRatingForMovie_Success() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findAverageRatingByMovieId(1L)).thenReturn(8.5);

        // Act
        Double result = ratingService.getAverageRatingForMovie(1L);

        // Assert
        assertEquals(8.5, result);
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).findAverageRatingByMovieId(1L);
    }

    @Test
    void testGetAverageRatingForMovie_NoRatings_ReturnsZero() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findAverageRatingByMovieId(1L)).thenReturn(null);

        // Act
        Double result = ratingService.getAverageRatingForMovie(1L);

        // Assert
        assertEquals(0.0, result);
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).findAverageRatingByMovieId(1L);
    }

    @Test
    void testGetRatingCountForMovie_Success() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.countRatingsByMovieId(1L)).thenReturn(5L);

        // Act
        Long result = ratingService.getRatingCountForMovie(1L);

        // Assert
        assertEquals(5L, result);
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).countRatingsByMovieId(1L);
    }

    @Test
    void testGetHighRatedRatings_Success() {
        // Arrange
        List<Rating> ratings = Arrays.asList(rating1);
        when(ratingRepository.findByMinScore(8)).thenReturn(ratings);

        // Act
        List<Rating> result = ratingService.getHighRatedRatings(8);

        // Assert
        assertEquals(1, result.size());
        verify(ratingRepository, times(1)).findByMinScore(8);
    }

    @Test
    void testGetHighRatedRatings_InvalidMinScore_ThrowsException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.getHighRatedRatings(15));
        assertEquals("Minimum score must be between 1 and 10", exception.getMessage());
        verify(ratingRepository, never()).findByMinScore(anyInt());
    }

    @Test
    void testGetHighRatedRatings_MinScoreBoundary_0_ThrowsException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.getHighRatedRatings(0));
        assertEquals("Minimum score must be between 1 and 10", exception.getMessage());
        verify(ratingRepository, never()).findByMinScore(anyInt());
    }

    @Test
    void testGetHighRatedRatings_MinScoreBoundary_1_Success() {
        // Arrange
        List<Rating> ratings = Arrays.asList(rating1);
        when(ratingRepository.findByMinScore(1)).thenReturn(ratings);

        // Act
        List<Rating> result = ratingService.getHighRatedRatings(1);

        // Assert
        assertEquals(1, result.size());
        verify(ratingRepository, times(1)).findByMinScore(1);
    }

    @Test
    void testGetHighRatedRatings_MinScoreBoundary_10_Success() {
        // Arrange
        List<Rating> ratings = Arrays.asList(rating1);
        when(ratingRepository.findByMinScore(10)).thenReturn(ratings);

        // Act
        List<Rating> result = ratingService.getHighRatedRatings(10);

        // Assert
        assertEquals(1, result.size());
        verify(ratingRepository, times(1)).findByMinScore(10);
    }

    @Test
    void testGetHighRatedRatings_MinScoreBoundary_11_ThrowsException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.getHighRatedRatings(11));
        assertEquals("Minimum score must be between 1 and 10", exception.getMessage());
        verify(ratingRepository, never()).findByMinScore(anyInt());
    }

    @Test
    void testUpdateRating_InvalidScore_ThrowsException() {
        // Arrange
        Rating invalidRating = new Rating(15, "Review", "Reviewer", null);
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.updateRating(1L, invalidRating));
        assertEquals("Rating score must be between 1 and 10", exception.getMessage());
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testUpdateRating_NullScore_ThrowsException() {
        // Arrange
        Rating invalidRating = new Rating(null, "Review", "Reviewer", null);
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.updateRating(1L, invalidRating));
        assertEquals("Rating score is required", exception.getMessage());
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testUpdateRating_NullReviewerName_ThrowsException() {
        // Arrange
        Rating invalidRating = new Rating(8, "Review", null, null);
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.updateRating(1L, invalidRating));
        assertEquals("Reviewer name is required", exception.getMessage());
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testUpdateRating_EmptyReviewerName_ThrowsException() {
        // Arrange
        Rating invalidRating = new Rating(8, "Review", "", null);
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> ratingService.updateRating(1L, invalidRating));
        assertEquals("Reviewer name is required", exception.getMessage());
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, never()).save(any());
    }
}
