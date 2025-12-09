package com.movies.movies.service;

import com.movies.movies.dto.AddRatingRequest;
import com.movies.movies.dto.RatingResponse;
import com.movies.movies.exception.MovieNotFoundException;
import com.movies.movies.model.Movie;
import com.movies.movies.model.Rating;
import com.movies.movies.repository.MovieRepository;
import com.movies.movies.repository.RatingRepository;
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
    private AddRatingRequest testRequest;

    @BeforeEach
    void setUp() {
        testMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovie.setId(1L);

        testRating = new Rating(testMovie, "TestUser", 5, "Great movie!");
        testRating.setId(1L);
        testRating.setCreatedAt(LocalDateTime.now());

        testRequest = new AddRatingRequest(1L, "TestUser", 5, "Great movie!");
    }

    @Test
    @DisplayName("addRating should successfully add a rating")
    void addRating_WhenMovieExists_ShouldAddRating() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        // Act
        RatingResponse result = ratingService.addRating(testRequest);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("TestUser", result.getUserName());
        assertEquals(5, result.getStars());
        assertEquals("Great movie!", result.getComment());
        assertNotNull(result.getCreatedAt());

        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    @DisplayName("addRating should throw exception when movie not found")
    void addRating_WhenMovieNotFound_ShouldThrowException() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest(999L, "TestUser", 5, "Great!");
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
                MovieNotFoundException.class,
                () -> ratingService.addRating(request)
        );

        assertTrue(exception.getMessage().contains("999"));
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    @DisplayName("getRatingsByMovieId should return all ratings for a movie")
    void getRatingsByMovieId_WhenMovieExists_ShouldReturnRatings() {
        // Arrange
        Rating rating2 = new Rating(testMovie, "User2", 4, "Good movie");
        rating2.setId(2L);
        rating2.setCreatedAt(LocalDateTime.now());

        List<Rating> ratings = Arrays.asList(testRating, rating2);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        // Act
        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("TestUser", result.get(0).getUserName());
        assertEquals("User2", result.get(1).getUserName());

        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("getRatingsByMovieId should return empty list when no ratings")
    void getRatingsByMovieId_WhenNoRatings_ShouldReturnEmptyList() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());

        // Act
        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getRatingsByMovieId should throw exception for non-existent movie")
    void getRatingsByMovieId_WhenMovieNotFound_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                MovieNotFoundException.class,
                () -> ratingService.getRatingsByMovieId(999L)
        );

        verify(ratingRepository, never()).findByMovieId(anyLong());
    }

    @Test
    @DisplayName("addRating should preserve all rating details")
    void addRating_ShouldPreserveAllRatingDetails() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest(1L, "DetailedUser", 3, "This is a detailed comment about the movie");
        
        Rating savedRating = new Rating(testMovie, "DetailedUser", 3, "This is a detailed comment about the movie");
        savedRating.setId(2L);
        savedRating.setCreatedAt(LocalDateTime.now());

        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        // Act
        RatingResponse result = ratingService.addRating(request);

        // Assert
        assertEquals("DetailedUser", result.getUserName());
        assertEquals(3, result.getStars());
        assertEquals("This is a detailed comment about the movie", result.getComment());
    }
}

