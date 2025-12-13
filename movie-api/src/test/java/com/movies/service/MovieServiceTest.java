package com.movies.service;

import com.movies.entity.Movie;
import com.movies.repository.MovieRepository;
import com.movies.exception.MovieNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie movie1;

    @BeforeEach
    void setUp() {
        movie1 = new Movie();
        movie1.setId(1L);
        movie1.setTitle("Inception");
        movie1.setDirector("Christopher Nolan");
        movie1.setReleaseYear(2010);
        movie1.setGenre("Sci-Fi");
    }

    // Test 1: Get all movies
    @Test
    void getAllMovies_ShouldReturnAllMovies() {
        // Arrange
        Movie movie2 = new Movie();
        movie2.setId(2L);
        movie2.setTitle("The Godfather");
        
        List<Movie> movies = Arrays.asList(movie1, movie2);
        when(movieRepository.findAll()).thenReturn(movies);

        // Act
        List<Movie> result = movieService.getAllMovies();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    // Test 2: Get movie by valid ID
    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));

        // Act
        Movie result = movieService.getMovieById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
        assertEquals("Christopher Nolan", result.getDirector());
        verify(movieRepository, times(1)).findById(1L);
    }

    // Test 3: Get movie by invalid ID (exception test)
    @Test
    void getMovieById_WithInvalidId_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(999L);
        });
        
        verify(movieRepository, times(1)).findById(999L);
    }

    // Test 4: Test search functionality
    @Test
    void searchMoviesByTitle_ShouldReturnMatchingMovies() {
        // Arrange
        List<Movie> movies = Arrays.asList(movie1);
        when(movieRepository.findByTitleContainingIgnoreCase("Incep")).thenReturn(movies);

        // Act
        List<Movie> result = movieService.searchMoviesByTitle("Incep");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        verify(movieRepository, times(1)).findByTitleContainingIgnoreCase("Incep");
    }

    // Test 5: Test movie creation validation
    @Test
    void createMovie_WithEmptyTitle_ShouldThrowException() {
        // Arrange
        Movie invalidMovie = new Movie();
        invalidMovie.setTitle(""); // Empty title

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            movieService.createMovie(invalidMovie);
        });
    }
}
