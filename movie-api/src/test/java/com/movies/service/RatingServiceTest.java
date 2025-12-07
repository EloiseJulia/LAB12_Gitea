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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RatingService Unit Tests")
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
        testMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovie.setId(1L);
        testRating = new Rating(testMovie, "TestUser", 5, "Amazing movie!");
        testRating.setId(1L);
    }

    @Test
    @DisplayName("addRating should successfully add rating when movie exists")
    void addRating_Success_WithValidData() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest(1L, "TestUser", 5, "Amazing movie!");
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        // Act
        RatingResponse result = ratingService.addRating(request);

        // Assert
        assertNotNull(result);
        assertEquals("TestUser", result.getUserName());
        assertEquals(5, result.getStars());
        assertEquals("Amazing movie!", result.getComment());
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    @DisplayName("addRating should throw MovieNotFoundException when movie does not exist")
    void addRating_ThrowsException_WhenMovieNotFound() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest(999L, "TestUser", 5, "Great!");
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(request));
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    @DisplayName("getRatingsByMovieId should return ratings when movie exists")
    void getRatingsByMovieId_ReturnsRatings() {
        // Arrange
        Rating rating2 = new Rating(testMovie, "User2", 4, "Good movie");
        rating2.setId(2L);
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(testRating, rating2));

        // Act
        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("TestUser", result.get(0).getUserName());
        assertEquals("User2", result.get(1).getUserName());
    }

    @Test
    @DisplayName("getRatingsByMovieId should return empty list when no ratings exist")
    void getRatingsByMovieId_ReturnsEmptyList_WhenNoRatings() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());

        // Act
        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getRatingsByMovieId should throw MovieNotFoundException when movie does not exist")
    void getRatingsByMovieId_ThrowsException_WhenMovieNotFound() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> ratingService.getRatingsByMovieId(999L));
    }

    @Test
    @DisplayName("Rating constants should have correct min and max values")
    void ratingConstants_HaveCorrectValues() {
        // Assert
        assertEquals(1, RatingService.MIN_RATING);
        assertEquals(5, RatingService.MAX_RATING);
    }
}
