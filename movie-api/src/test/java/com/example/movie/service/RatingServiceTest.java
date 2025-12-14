package com.example.movie.service;

import com.example.movie.dto.AddRatingRequest;
import com.example.movie.dto.RatingResponse;
import com.example.movie.exception.MovieNotFoundException;
import com.example.movie.model.Movie;
import com.example.movie.model.Rating;
import com.example.movie.repository.MovieRepository;
import com.example.movie.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RatingServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingService ratingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void addRating_shouldSaveAndReturnRating() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest(1L, "Test User", 5, "Great movie!");
        Movie movie = new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance");
        movie.setId(1L);
        
        Rating rating = new Rating(movie, "Test User", 5, "Great movie!");
        rating.setId(1L);
        rating.setCreatedAt(LocalDateTime.now());
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating);

        // Act
        RatingResponse result = ratingService.addRating(request);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test User", result.getUserName());
        assertEquals(5, result.getStars());
        assertEquals("Great movie!", result.getComment());
        verify(movieRepository).findById(1L);
        verify(ratingRepository).save(any(Rating.class));
    }

    @Test
    void addRating_shouldThrowExceptionWhenMovieNotFound() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest(1L, "Test User", 5, "Great movie!");
        when(movieRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(request));
        verify(movieRepository).findById(1L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void getRatingsByMovieId_shouldReturnRatingsWhenMovieExists() {
        // Arrange
        Movie movie = new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance");
        movie.setId(1L);
        
        Rating rating = new Rating(movie, "Test User", 5, "Great movie!");
        rating.setId(1L);
        rating.setCreatedAt(LocalDateTime.now());
        
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(java.util.Arrays.asList(rating));

        // Act
        var result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("Test User", result.get(0).getUserName());
        verify(movieRepository).existsById(1L);
        verify(ratingRepository).findByMovieId(1L);
    }

    @Test
    void getRatingsByMovieId_shouldThrowExceptionWhenMovieNotFound() {
        // Arrangement
        when(movieRepository.existsById(1L)).thenReturn(false);

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> ratingService.getRatingsByMovieId(1L));
        verify(movieRepository).existsById(1L);
        verify(ratingRepository, never()).findByMovieId(1L);
    }
}