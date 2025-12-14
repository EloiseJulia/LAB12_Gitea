package com.movie.service;

import com.movie.dto.MovieResponse;
import com.movie.exception.MovieNotFoundException;
import com.movie.model.Movie;
import com.movie.model.Rating;
import com.movie.repository.MovieRepository;
import com.movie.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {
    
    @Mock
    private MovieRepository movieRepository;
    
    @Mock
    private RatingRepository ratingRepository;
    
    @InjectMocks
    private MovieService movieService;
    
    private Movie movie;
    
    @BeforeEach
    void setUp() {
        movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
    }
    
    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());
        
        // Act
        MovieResponse response = movieService.getMovieById(1L);
        
        // Assert
        assertNotNull(response);
        assertEquals("Inception", response.getTitle());
        assertEquals("Christopher Nolan", response.getDirector());
        assertEquals(2010, response.getReleaseYear());
        assertEquals("Sci-Fi", response.getGenre());
        verify(movieRepository, times(1)).findById(1L);
    }
    
    @Test
    void getMovieById_WithInvalidId_ShouldThrowMovieNotFoundException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(999L);
        });
        verify(movieRepository, times(1)).findById(999L);
    }
    
    @Test
    void getAverageRating_WithRatings_ShouldCalculateCorrectly() {
        // Arrange
        Rating rating1 = new Rating(movie, "User1", 5, "Excellent");
        Rating rating2 = new Rating(movie, "User2", 3, "Good");
        
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));
        
        // Act
        Double average = movieService.getAverageRating(1L);
        
        // Assert
        assertNotNull(average);
        assertEquals(4.0, average);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }
}