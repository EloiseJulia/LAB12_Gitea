package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.InvalidRatingException;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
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
        testMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovie.setId(1L);

        validRequest = new AddRatingRequest();
        validRequest.setMovieId(1L);
        validRequest.setUserName("john_doe");
        validRequest.setStars(5);
        validRequest.setComment("Great movie!");
    }

    @Test
    void testAddRating_CreatesRating_WhenValidRequest() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        Rating savedRating = new Rating();
        savedRating.setId(1L);
        savedRating.setMovie(testMovie);
        savedRating.setUserName("john_doe");
        savedRating.setStars(5);
        savedRating.setComment("Great movie!");
        savedRating.setCreatedAt(LocalDateTime.now());
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        // Act
        RatingResponse result = ratingService.addRating(validRequest);

        // Assert
        assertNotNull(result);
        assertEquals("john_doe", result.getUserName());
        assertEquals(5, result.getStars());
        assertEquals("Great movie!", result.getComment());
        verify(movieRepository).findById(1L);
        verify(ratingRepository).save(any(Rating.class));
    }

    @Test
    void testAddRating_ThrowsException_WhenMovieNotFound() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(999L);
        request.setUserName("test");
        request.setStars(5);

        assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(request));
        verify(movieRepository).findById(999L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testAddRating_ThrowsException_WhenStarsBelowMinimum() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("test");
        request.setStars(0);

        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> ratingService.addRating(request));
        verify(movieRepository).findById(1L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testAddRating_ThrowsException_WhenStarsAboveMaximum() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("test");
        request.setStars(6);

        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> ratingService.addRating(request));
        verify(movieRepository).findById(1L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testAddRating_ThrowsException_WhenStarsIsNull() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("test");
        request.setStars(null);

        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> ratingService.addRating(request));
        verify(movieRepository).findById(1L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testGetRatingsByMovieId_ReturnsEmptyList_WhenNoRatingsExist() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());

        // Act
        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(movieRepository).findById(1L);
        verify(ratingRepository).findByMovieId(1L);
    }

    @Test
    void testGetRatingsByMovieId_ReturnsAllRatings_WhenRatingsExist() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        List<Rating> ratings = new ArrayList<>();
        Rating rating1 = new Rating();
        rating1.setId(1L);
        rating1.setUserName("user1");
        rating1.setStars(5);
        rating1.setComment("Great!");
        rating1.setCreatedAt(LocalDateTime.now());
        ratings.add(rating1);

        Rating rating2 = new Rating();
        rating2.setId(2L);
        rating2.setUserName("user2");
        rating2.setStars(4);
        rating2.setComment("Good");
        rating2.setCreatedAt(LocalDateTime.now());
        ratings.add(rating2);

        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        // Act
        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("user1", result.get(0).getUserName());
        assertEquals(5, result.get(0).getStars());
        assertEquals("user2", result.get(1).getUserName());
        assertEquals(4, result.get(1).getStars());
        verify(movieRepository).findById(1L);
        verify(ratingRepository).findByMovieId(1L);
    }

    @Test
    void testAddRating_SetsCreatedAtTimestamp() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        ArgumentCaptor<Rating> ratingCaptor = ArgumentCaptor.forClass(Rating.class);
        Rating savedRating = new Rating();
        savedRating.setId(1L);
        savedRating.setCreatedAt(LocalDateTime.now());
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        // Act
        ratingService.addRating(validRequest);

        // Assert
        verify(ratingRepository).save(ratingCaptor.capture());
        Rating capturedRating = ratingCaptor.getValue();
        assertNotNull(capturedRating.getCreatedAt());
    }
}

