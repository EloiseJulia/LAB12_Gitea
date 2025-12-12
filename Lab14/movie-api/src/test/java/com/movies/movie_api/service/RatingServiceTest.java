package com.movies.movie_api.service;

import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.entity.Rating;
import com.movies.movie_api.repository.RatingRepository;
import com.movies.movie_api.service.impl.RatingServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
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
    private MovieService movieService;

    @InjectMocks
    private RatingServiceImpl ratingService;

    private Rating testRating;
    private Movie testMovie;

    @BeforeEach
    void setUp() {
        // 初始化测试电影
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Inception");
        testMovie.setReleaseYear(2010);

        // 初始化测试评分
        testRating = new Rating();
        testRating.setId(1L);
        testRating.setValue(5);
        testRating.setComment("Great movie!");
        testRating.setMovie(testMovie);
    }

    @Test
    void getAllRatings_ShouldReturnAllRatings() {
        // Arrange
        List<Rating> ratings = new ArrayList<>();
        ratings.add(testRating);
        when(ratingRepository.findAll()).thenReturn(ratings);

        // Act
        List<Rating> result = ratingService.getAllRatings();

        // Assert
        assertEquals(1, result.size());
        assertEquals(5, result.get(0).getValue());
        verify(ratingRepository, times(1)).findAll();
    }

    @Test
    void getRatingById_WithValidId_ShouldReturnRating() {
        // Arrange
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(testRating));

        // Act
        Rating result = ratingService.getRatingById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(5, result.getValue());
        verify(ratingRepository, times(1)).findById(1L);
    }

    @Test
    void getRatingById_WithInvalidId_ShouldThrowException() {
        // Arrange
        when(ratingRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            ratingService.getRatingById(99L);
        });

        assertEquals("Rating not found with id: 99", exception.getMessage());
        verify(ratingRepository, times(1)).findById(99L);
    }

    @Test
    void createRating_WithValidMovie_ShouldSaveRating() {
        // Arrange
        when(movieService.getMovieById(1L)).thenReturn(testMovie);
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        // Act
        Rating result = ratingService.createRating(testRating);

        // Assert
        assertNotNull(result);
        assertEquals(5, result.getValue());
        assertEquals(testMovie.getId(), result.getMovie().getId());
        verify(movieService, times(1)).getMovieById(1L);
        verify(ratingRepository, times(1)).save(testRating);
    }

    @Test
    void updateRating_WithValidData_ShouldUpdateRating() {
        // Arrange
        Rating updatedRating = new Rating();
        updatedRating.setValue(4);
        updatedRating.setComment("Updated comment");
        updatedRating.setMovie(testMovie);

        when(ratingRepository.findById(1L)).thenReturn(Optional.of(testRating));
        when(movieService.getMovieById(1L)).thenReturn(testMovie);
        when(ratingRepository.save(any(Rating.class))).thenReturn(updatedRating);

        // Act
        Rating result = ratingService.updateRating(1L, updatedRating);

        // Assert
        assertNotNull(result);
        assertEquals(4, result.getValue());
        assertEquals("Updated comment", result.getComment());
        verify(ratingRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void deleteRating_WithValidId_ShouldDeleteRating() {
        // Arrange
        when(ratingRepository.existsById(1L)).thenReturn(true);
        doNothing().when(ratingRepository).deleteById(1L);

        // Act
        ratingService.deleteRating(1L);

        // Assert
        verify(ratingRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteRating_WithInvalidId_ShouldThrowException() {
        // Arrange
        when(ratingRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            ratingService.deleteRating(99L);
        });

        assertEquals("Rating not found with id: 99", exception.getMessage());
        verify(ratingRepository, times(1)).existsById(99L);
        verify(ratingRepository, never()).deleteById(anyLong());
    }
}