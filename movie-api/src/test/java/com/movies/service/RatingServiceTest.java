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

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    private Movie testMovie;
    private Rating testRating;

    @BeforeEach
    void setUp() {
        testMovie = new Movie("The Matrix", "Wachowski Brothers", 
                LocalDate.of(1999, 3, 31), 136);
        testMovie.setId(1L);

        testRating = new Rating(9, "Excellent movie!", testMovie);
        testRating.setId(1L);
    }

    @Test
    void testCreateRating_WhenMovieExists_ShouldCreateAndReturnRating() {
        // Arrange
        Rating newRating = new Rating(8, "Great film", testMovie);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(newRating);

        // Act
        Rating result = ratingService.createRating(1L, newRating);

        // Assert
        assertNotNull(result);
        assertEquals(8, result.getScore());
        assertEquals("Great film", result.getComment());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(newRating);
    }

    @Test
    void testCreateRating_WhenMovieDoesNotExist_ShouldThrowException() {
        // Arrange
        Rating newRating = new Rating(8, "Great film", null);
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            ratingService.createRating(999L, newRating);
        });
        verify(movieRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testGetRatingsByMovieId_ShouldReturnListOfRatings() {
        // Arrange
        List<Rating> ratings = Arrays.asList(testRating);
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        // Act
        List<Rating> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(9, result.get(0).getScore());
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    void testGetRatingById_WhenRatingExists_ShouldReturnRating() {
        // Arrange
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(testRating));

        // Act
        Rating result = ratingService.getRatingById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(9, result.getScore());
        assertEquals("Excellent movie!", result.getComment());
        verify(ratingRepository, times(1)).findById(1L);
    }

    @Test
    void testGetRatingById_WhenRatingDoesNotExist_ShouldThrowException() {
        // Arrange
        when(ratingRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            ratingService.getRatingById(999L);
        });
        verify(ratingRepository, times(1)).findById(999L);
    }

    @Test
    void testUpdateRating_WhenRatingExists_ShouldUpdateAndReturnRating() {
        // Arrange
        Rating updatedDetails = new Rating(10, "Perfect movie!", testMovie);
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(testRating));
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        // Act
        Rating result = ratingService.updateRating(1L, updatedDetails);

        // Assert
        assertNotNull(result);
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(testRating);
    }

    @Test
    void testUpdateRating_WhenRatingDoesNotExist_ShouldThrowException() {
        // Arrange
        Rating updatedDetails = new Rating(10, "Perfect movie!", testMovie);
        when(ratingRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            ratingService.updateRating(999L, updatedDetails);
        });
        verify(ratingRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testDeleteRating_WhenRatingExists_ShouldDeleteRating() {
        // Arrange
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(testRating));
        doNothing().when(ratingRepository).delete(testRating);

        // Act
        ratingService.deleteRating(1L);

        // Assert
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).delete(testRating);
    }

    @Test
    void testDeleteRating_WhenRatingDoesNotExist_ShouldThrowException() {
        // Arrange
        when(ratingRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            ratingService.deleteRating(999L);
        });
        verify(ratingRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).delete(any());
    }
}

