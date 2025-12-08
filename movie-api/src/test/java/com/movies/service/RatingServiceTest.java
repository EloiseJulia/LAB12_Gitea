package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.exception.MovieNotFoundException;
import com.movies.exception.InvalidRatingException;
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
import java.util.Arrays;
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
    private AddRatingRequest validRequest;

    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Inception");

        validRequest = new AddRatingRequest();
        validRequest.setMovieId(1L);
        validRequest.setUserName("Test User");
        validRequest.setStars(4);
        validRequest.setComment("Good movie");
    }

    @Test
    void addRating_WithValidRequest_ShouldCreateRating() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> {
            Rating rating = invocation.getArgument(0);
            rating.setId(1L);
            rating.setCreatedAt(LocalDateTime.now());
            return rating;
        });

        // Act
        var result = ratingService.addRating(validRequest);

        // Assert
        assertNotNull(result);
        assertEquals("Test User", result.getUserName());
        assertEquals(4, result.getStars());
        assertEquals("Good movie", result.getComment());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void addRating_WithNonExistentMovie_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            AddRatingRequest request = new AddRatingRequest();
            request.setMovieId(999L);
            request.setUserName("Test");
            request.setStars(3);
            ratingService.addRating(request);
        });
        verify(movieRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void addRating_WithInvalidStars_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> {
            AddRatingRequest request = new AddRatingRequest();
            request.setMovieId(1L);
            request.setUserName("Test");
            request.setStars(6); // Invalid: should be 1-5
            ratingService.addRating(request);
        });
    }

    @Test
    void getRatingsByMovieId_WithValidMovie_ShouldReturnRatings() {
        // Arrange
        Rating rating1 = new Rating();
        rating1.setId(1L);
        rating1.setUserName("User1");
        rating1.setStars(5);

        Rating rating2 = new Rating();
        rating2.setId(2L);
        rating2.setUserName("User2");
        rating2.setStars(4);

        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));

        // Act
        var result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    void getRatingsByMovieId_WithNonExistentMovie_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.getRatingsByMovieId(999L);
        });
    }

    @Test
    void addRating_WithNullUserName_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> {
            AddRatingRequest request = new AddRatingRequest();
            request.setMovieId(1L);
            request.setUserName(null);
            request.setStars(3);
            ratingService.addRating(request);
        });
    }
}