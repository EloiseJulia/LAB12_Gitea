package com.movies.service;

import com.movies.entity.Rating;
import com.movies.exception.InvalidRatingException;
import com.movies.exception.MovieNotFoundException;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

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

    @Test
    void shouldAddRatingWhenValid() {
        // Arrange
        Long movieId = 1L;
        Rating rating = new Rating(null, 5, "Great", null);
        when(movieRepository.existsById(movieId)).thenReturn(true);
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Rating savedRating = ratingService.addRating(movieId, rating);

        // Assert
        assertNotNull(savedRating);
        assertEquals(movieId, savedRating.getMovieId());
        verify(ratingRepository).save(rating);
    }

    @Test
    void shouldThrowExceptionWhenMovieNotFound() {
        // Arrange
        Long movieId = 999L;
        Rating rating = new Rating(null, 5, "Great", null);
        when(movieRepository.existsById(movieId)).thenReturn(false);

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(movieId, rating));
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenScoreIsNegative() {
        // Arrange
        Long movieId = 1L;
        Rating rating = new Rating(null, -1, "Bad", null);
        when(movieRepository.existsById(movieId)).thenReturn(true);

        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> ratingService.addRating(movieId, rating));
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenScoreIsTooHigh() {
        // Arrange
        Long movieId = 1L;
        Rating rating = new Rating(null, 6, "Too High", null);
        when(movieRepository.existsById(movieId)).thenReturn(true);

        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> ratingService.addRating(movieId, rating));
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void shouldGetRatingsByMovieId() {
        // Arrange
        Long movieId = 1L;
        when(movieRepository.existsById(movieId)).thenReturn(true);
        when(ratingRepository.findByMovieId(movieId)).thenReturn(Collections.emptyList());

        // Act
        List<Rating> ratings = ratingService.getRatingsByMovieId(movieId);

        // Assert
        assertNotNull(ratings);
        verify(ratingRepository).findByMovieId(movieId);
    }
}

