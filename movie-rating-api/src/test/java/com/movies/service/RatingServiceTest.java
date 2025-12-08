package com.movies.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("RatingService Unit Tests")
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    private RatingService ratingService;

    @BeforeEach
    void setUp() {
        ratingService = new RatingService(ratingRepository, movieRepository);
    }

    @Test
    @DisplayName("Should add rating successfully")
    void testAddRating_Success() {
        // Arrange
        Movie movie = new Movie("The Matrix", "Lana Wachowski", 1999, "Sci-Fi");
        movie.setId(1L);
        
        AddRatingRequest request = new AddRatingRequest(1L, "Alice", 5, "Excellent!");
        
        Rating savedRating = new Rating(movie, "Alice", 5, "Excellent!", LocalDateTime.now());
        savedRating.setId(1L);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        // Act
        RatingResponse result = ratingService.addRating(request);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Alice", result.getUserName());
        assertEquals(5, result.getStars());
        assertEquals("Excellent!", result.getComment());
        
        ArgumentCaptor<Rating> ratingCaptor = ArgumentCaptor.forClass(Rating.class);
        verify(ratingRepository, times(1)).save(ratingCaptor.capture());
        
        Rating capturedRating = ratingCaptor.getValue();
        assertEquals("Alice", capturedRating.getUserName());
        assertEquals(5, capturedRating.getStars());
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when adding rating to non-existent movie")
    void testAddRating_MovieNotFound() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest(999L, "Alice", 5, "Good!");
        
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(request));
        verify(movieRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should retrieve all ratings for a movie")
    void testGetRatingsByMovieId_Success() {
        // Arrange
        Movie movie = new Movie("The Matrix", "Lana Wachowski", 1999, "Sci-Fi");
        movie.setId(1L);
        
        Rating rating1 = new Rating(movie, "Alice", 5, "Excellent!", LocalDateTime.now());
        rating1.setId(1L);
        Rating rating2 = new Rating(movie, "Bob", 4, "Great!", LocalDateTime.now());
        rating2.setId(2L);
        
        List<Rating> ratings = new ArrayList<>();
        ratings.add(rating1);
        ratings.add(rating2);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        // Act
        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Alice", result.get(0).getUserName());
        assertEquals("Bob", result.get(1).getUserName());
        assertEquals(5, result.get(0).getStars());
        assertEquals(4, result.get(1).getStars());
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when retrieving ratings for non-existent movie")
    void testGetRatingsByMovieId_MovieNotFound() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> ratingService.getRatingsByMovieId(999L));
        verify(movieRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should return empty list when movie has no ratings")
    void testGetRatingsByMovieId_NoRatings() {
        // Arrange
        Movie movie = new Movie("The Matrix", "Lana Wachowski", 1999, "Sci-Fi");
        movie.setId(1L);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());

        // Act
        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.size());
    }
}
