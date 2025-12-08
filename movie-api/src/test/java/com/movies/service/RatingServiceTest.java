package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RatingService.
 * Uses Mockito to mock RatingRepository and MovieRepository.
 */
@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    private Movie testMovie;
    private AddRatingRequest validRequest;

    @BeforeEach
    void setUp() {
        testMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovie.setId(1L);

        validRequest = new AddRatingRequest();
        validRequest.setMovieId(1L);
        validRequest.setUserName("TestUser");
        validRequest.setStars(5);
        validRequest.setComment("Excellent movie!");
    }

    @Test
    @DisplayName("Should add rating successfully for existing movie")
    void addRating_ShouldAddRatingSuccessfully() {
        // Arrange
        Rating savedRating = new Rating(testMovie, "TestUser", 5, "Excellent movie!");
        savedRating.setId(1L);
        savedRating.setCreatedAt(LocalDateTime.now());

        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        // Act
        RatingResponse result = ratingService.addRating(validRequest);

        // Assert
        assertNotNull(result);
        assertEquals("TestUser", result.getUserName());
        assertEquals(5, result.getStars());
        assertEquals("Excellent movie!", result.getComment());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when adding rating for non-existent movie")
    void addRating_ShouldThrowExceptionWhenMovieNotFound() {
        // Arrange
        validRequest.setMovieId(999L);
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
                MovieNotFoundException.class,
                () -> ratingService.addRating(validRequest)
        );
        assertTrue(exception.getMessage().contains("999"));
        verify(ratingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when movie ID is null")
    void addRating_ShouldThrowExceptionWhenMovieIdIsNull() {
        // Arrange
        validRequest.setMovieId(null);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ratingService.addRating(validRequest)
        );
        assertEquals("Movie ID cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should return ratings for existing movie")
    void getRatingsByMovieId_ShouldReturnRatings() {
        // Arrange
        Rating rating1 = new Rating(testMovie, "User1", 5, "Great!");
        rating1.setId(1L);
        rating1.setCreatedAt(LocalDateTime.now());

        Rating rating2 = new Rating(testMovie, "User2", 4, "Good");
        rating2.setId(2L);
        rating2.setCreatedAt(LocalDateTime.now());

        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));

        // Act
        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertEquals(2, result.size());
        assertEquals("User1", result.get(0).getUserName());
        assertEquals("User2", result.get(1).getUserName());
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("Should return empty list when movie has no ratings")
    void getRatingsByMovieId_ShouldReturnEmptyListWhenNoRatings() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());

        // Act
        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when getting ratings for non-existent movie")
    void getRatingsByMovieId_ShouldThrowExceptionWhenMovieNotFound() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
                MovieNotFoundException.class,
                () -> ratingService.getRatingsByMovieId(999L)
        );
        assertTrue(exception.getMessage().contains("999"));
        verify(ratingRepository, never()).findByMovieId(any());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when movie ID is null for getRatingsByMovieId")
    void getRatingsByMovieId_ShouldThrowExceptionWhenIdIsNull() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> ratingService.getRatingsByMovieId(null)
        );
        assertEquals("Movie ID cannot be null", exception.getMessage());
    }
}

