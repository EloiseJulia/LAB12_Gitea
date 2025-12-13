package com.movies.service;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import com.movies.exception.MovieNotFoundException;
import com.movies.exception.RatingNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    private Movie testMovie;
    private Rating testRating;
    private Validator validator;

    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Test Movie");

        testRating = new Rating();
        testRating.setId(1L);
        testRating.setScore(4);
        testRating.setComment("Good movie");
        testRating.setMovie(testMovie);

        // Setup validator for validation tests
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    // Test 1: Get ratings by movie ID
    @Test
    void getRatingsByMovieId_ShouldReturnRatings() {
        // Arrange
        List<Rating> ratings = Arrays.asList(testRating);
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        // Act
        List<Rating> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(4, result.get(0).getScore());
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    // Test 2: Get rating by ID
    @Test
    void getRatingById_WithValidId_ShouldReturnRating() {
        // Arrange
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(testRating));

        // Act
        Rating result = ratingService.getRatingById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(4, result.getScore());
        assertEquals("Good movie", result.getComment());
        verify(ratingRepository, times(1)).findById(1L);
    }

    // Test 3: Get rating by invalid ID (exception test)
    @Test
    void getRatingById_WithInvalidId_ShouldThrowException() {
        // Arrange
        when(ratingRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RatingNotFoundException.class, () -> {
            ratingService.getRatingById(999L);
        });
        
        verify(ratingRepository, times(1)).findById(999L);
    }

    // Test 4: Add rating with valid score
    @Test
    void addRatingToMovie_WithValidScore_ShouldSaveRating() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        Rating newRating = new Rating();
        newRating.setScore(4);
        newRating.setComment("Excellent movie");

        // Act
        Rating result = ratingService.addRatingToMovie(1L, newRating);

        // Assert
        assertNotNull(result);
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    // Test 5: Add rating with invalid score (too low)
    @Test
    void addRatingToMovie_WithScoreTooLow_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        Rating invalidRating = new Rating();
        invalidRating.setScore(0); // Invalid: less than 1

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ratingService.addRatingToMovie(1L, invalidRating);
        });
        
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    // Test 6: Add rating with invalid score (too high)
    @Test
    void addRatingToMovie_WithScoreTooHigh_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        Rating invalidRating = new Rating();
        invalidRating.setScore(6); // Invalid: greater than 5

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ratingService.addRatingToMovie(1L, invalidRating);
        });
        
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    // Test 7: Add rating to non-existent movie
    @Test
    void addRatingToMovie_WithInvalidMovieId_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        Rating newRating = new Rating();
        newRating.setScore(4);

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRatingToMovie(999L, newRating);
        });
        
        verify(movieRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }
}
