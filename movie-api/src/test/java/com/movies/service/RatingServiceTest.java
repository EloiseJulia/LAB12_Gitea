package com.movies.service;

import com.movies.exception.MovieNotFoundException;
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

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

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

    private Movie testMovie;
    private Rating testRating;

    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("The Matrix");
        testMovie.setDirector("Wachowski Brothers");
        testMovie.setReleaseDate(LocalDate.of(1999, 3, 31));
        testMovie.setDuration(136);

        testRating = new Rating();
        testRating.setId(1L);
        testRating.setMovie(testMovie);
        testRating.setScore(9);
        testRating.setComment("Excellent movie!");
    }

    @Test
    void testCreateRating_WithValidData_ShouldSaveAndReturnRating() {
        // Arrange
        Rating newRating = new Rating();
        newRating.setScore(8);
        newRating.setComment("Great film");

        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(newRating);

        // Act
        Rating result = ratingService.createRating(1L, newRating);

        // Assert
        assertNotNull(result);
        assertEquals(8, result.getScore());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(newRating);
    }

    @Test
    void testCreateRating_WhenMovieDoesNotExist_ShouldThrowException() {
        // Arrange
        Rating newRating = new Rating();
        newRating.setScore(8);

        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.createRating(999L, newRating);
        });
        verify(movieRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testCreateRating_WithScoreBelowMinimum_ShouldThrowException() {
        // Arrange
        Rating invalidRating = new Rating();
        invalidRating.setScore(0);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ratingService.createRating(1L, invalidRating);
        });
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testCreateRating_WithScoreAboveMaximum_ShouldThrowException() {
        // Arrange
        Rating invalidRating = new Rating();
        invalidRating.setScore(11);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ratingService.createRating(1L, invalidRating);
        });
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void testGetRatingsByMovieId_WhenMovieExists_ShouldReturnRatings() {
        // Arrange
        List<Rating> ratings = Arrays.asList(testRating);
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        // Act
        List<Rating> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(9, result.get(0).getScore());
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    void testGetRatingsByMovieId_WhenMovieDoesNotExist_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.getRatingsByMovieId(999L);
        });
        verify(movieRepository, times(1)).existsById(999L);
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }

    @Test
    void testGetRatingById_WhenRatingExists_ShouldReturnRating() {
        // Arrange
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(testRating));

        // Act
        Rating result = ratingService.getRatingById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(9, result.getScore());
        verify(ratingRepository, times(1)).findById(1L);
    }

    @Test
    void testGetRatingById_WhenRatingDoesNotExist_ShouldThrowException() {
        // Arrange
        when(ratingRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ratingService.getRatingById(999L);
        });
        verify(ratingRepository, times(1)).findById(999L);
    }

    @Test
    void testUpdateRating_WithValidData_ShouldUpdateAndReturnRating() {
        // Arrange
        Rating updatedDetails = new Rating();
        updatedDetails.setScore(10);
        updatedDetails.setComment("Perfect!");

        when(ratingRepository.findById(1L)).thenReturn(Optional.of(testRating));
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        // Act
        Rating result = ratingService.updateRating(1L, updatedDetails);

        // Assert
        assertNotNull(result);
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void testDeleteRating_WhenRatingExists_ShouldDeleteRating() {
        // Arrange
        when(ratingRepository.existsById(1L)).thenReturn(true);
        doNothing().when(ratingRepository).deleteById(1L);

        // Act
        ratingService.deleteRating(1L);

        // Assert
        verify(ratingRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).deleteById(1L);
    }
}

