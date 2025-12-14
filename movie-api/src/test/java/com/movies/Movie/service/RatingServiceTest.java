package com.movies.Movie.service;

import com.movies.Movie.dto.AddRatingRequest;
import com.movies.Movie.dto.RatingResponse;
import com.movies.Movie.exception.InvalidRatingException;
import com.movies.Movie.exception.MovieNotFoundException;
import com.movies.Movie.model.Movie;
import com.movies.Movie.model.Rating;
import com.movies.Movie.repository.MovieRepository;
import com.movies.Movie.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    private AddRatingRequest validRequest;
    private AddRatingRequest duplicateRequest;
    private AddRatingRequest invalidScoreRequest;
    private Rating rating;

    @BeforeEach
    void setUp() {
        movie = new Movie(1L, "Inception", "Sci-Fi", 2010, List.of());
        validRequest = new AddRatingRequest();
        validRequest.setUsername("alice");
        validRequest.setScore(4.5);
        validRequest.setComment("Great movie!");

        duplicateRequest = new AddRatingRequest();
        duplicateRequest.setUsername("alice");
        duplicateRequest.setScore(5.0);

        invalidScoreRequest = new AddRatingRequest();
        invalidScoreRequest.setUsername("bob");
        invalidScoreRequest.setScore(6.0);

        rating = new Rating(1L, "alice", 4.5, "Great movie!", movie);
    }

    @Test
    void addRating_WithValidRequest_ShouldReturnRatingResponse() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.existsByMovieIdAndUsername(1L, "alice")).thenReturn(false);
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating);
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);

        // Act
        RatingResponse result = ratingService.addRating(1L, validRequest);

        // Assert
        assertNotNull(result);
        assertEquals("alice", result.getUsername());
        assertEquals(4.5, result.getScore());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void addRating_WithDuplicateUser_ShouldThrowInvalidRatingException() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.existsByMovieIdAndUsername(1L, "alice")).thenReturn(true);

        // Act & Assert
        InvalidRatingException exception = assertThrows(
                InvalidRatingException.class,
                () -> ratingService.addRating(1L, duplicateRequest)
        );
        assertEquals("User alice has already rated this movie", exception.getMessage());
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void addRating_WithInvalidScore_ShouldThrowInvalidRatingException() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.existsByMovieIdAndUsername(1L, "bob")).thenReturn(false);

        // Act & Assert
        InvalidRatingException exception = assertThrows(
                InvalidRatingException.class,
                () -> ratingService.addRating(1L, invalidScoreRequest)
        );
        assertEquals("Score must be between 1.0 and 5.0", exception.getMessage());
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void getRatingsByMovieId_WhenMovieExists_ShouldReturnRatingResponses() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of(rating));

        // Act
        List<RatingResponse> results = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertEquals(1, results.size());
        assertEquals(4.5, results.get(0).getScore());
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    void getRatingsByMovieId_WhenMovieDoesNotExist_ShouldThrowMovieNotFoundException() {
        // Arrange
        when(movieRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
                MovieNotFoundException.class,
                () -> ratingService.getRatingsByMovieId(99L)
        );
        assertEquals("Movie with ID 99 not found", exception.getMessage());
    }
}