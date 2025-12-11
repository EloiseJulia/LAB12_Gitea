package com.movies.service;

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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {
    
    @Mock
    private MovieRepository movieRepository;
    
    @Mock
    private RatingRepository ratingRepository;
    
    @InjectMocks
    private MovieService movieService;
    
    private Movie movie1;
    private Movie movie2;
    
    @BeforeEach
    void setUp() {
        movie1 = new Movie("Inception", "Christopher Nolan", 2010);
        movie1.setId(1L);
        
        movie2 = new Movie("The Dark Knight", "Christopher Nolan", 2008);
        movie2.setId(2L);
    }
    
    @Test
    void testGetAllMovies_Success() {
        // Arrange
        List<Movie> movies = Arrays.asList(movie1, movie2);
        when(movieRepository.findAll()).thenReturn(movies);
        
        // Act
        List<Movie> result = movieService.getAllMovies();
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(movieRepository, times(1)).findAll();
    }
    
    @Test
    void testGetMovieById_Success() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));
        
        // Act
        Movie result = movieService.getMovieById(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
        verify(movieRepository, times(1)).findById(1L);
    }
    
    @Test
    void testGetMovieById_NotFound() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            movieService.getMovieById(999L);
        });
        verify(movieRepository, times(1)).findById(999L);
    }
    
    @Test
    void testCreateMovie_Success() {
        // Arrange
        Movie newMovie = new Movie("Interstellar", "Christopher Nolan", 2014);
        when(movieRepository.save(any(Movie.class))).thenReturn(newMovie);
        
        // Act
        Movie result = movieService.createMovie(newMovie);
        
        // Assert
        assertNotNull(result);
        assertEquals("Interstellar", result.getTitle());
        verify(movieRepository, times(1)).save(newMovie);
    }
    
    @Test
    void testUpdateMovie_Success() {
        // Arrange
        Movie updatedDetails = new Movie("Inception Updated", "Chris Nolan", 2010);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));
        when(movieRepository.save(any(Movie.class))).thenReturn(movie1);
        
        // Act
        Movie result = movieService.updateMovie(1L, updatedDetails);
        
        // Assert
        assertNotNull(result);
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, times(1)).save(any(Movie.class));
    }
    
    @Test
    void testDeleteMovie_Success() {
        // Arrange
        doNothing().when(movieRepository).deleteById(1L);
        
        // Act
        movieService.deleteMovie(1L);
        
        // Assert
        verify(movieRepository, times(1)).deleteById(1L);
    }
    
    @Test
    void testSearchMoviesByDirector_Success() {
        // Arrange
        List<Movie> nolanMovies = Arrays.asList(movie1, movie2);
        when(movieRepository.findByDirectorContainingIgnoreCase("Nolan"))
            .thenReturn(nolanMovies);
        
        // Act
        List<Movie> result = movieService.searchMoviesByDirector("Nolan");
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(movieRepository, times(1))
            .findByDirectorContainingIgnoreCase("Nolan");
    }
    
    @Test
    void testCalculateAverageRating_NoRatings() {
        // Arrange
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());
        
        // Act
        Double result = movieService.calculateAverageRating(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(0.0, result, 0.001);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }
    
    @Test
    void testGetMovieByTitle_Success() {
        // Arrange
        when(movieRepository.findByTitle("Inception")).thenReturn(Optional.of(movie1));
        
        // Act
        Movie result = movieService.getMovieByTitle("Inception");
        
        // Assert
        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
        verify(movieRepository, times(1)).findByTitle("Inception");
    }
    
    @Test
    void testGetMovieByTitle_NotFound() {
        // Arrange
        when(movieRepository.findByTitle("NonExistent")).thenReturn(Optional.empty());
        
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            movieService.getMovieByTitle("NonExistent");
        });
        
        assertTrue(exception.getMessage().contains("Movie not found"));
        verify(movieRepository, times(1)).findByTitle("NonExistent");
    }
}
