package com.movies.service;

import com.movies.entity.Movie;
import com.movies.exception.ResourceNotFoundException;
import com.movies.repository.MovieRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {
    
    @Mock
    private MovieRepository movieRepository;
    
    @InjectMocks
    private MovieService movieService;
    
    private Movie testMovie;
    
    @BeforeEach
    void setUp() {
        testMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovie.setId(1L);
    }
    
    @Test
    void getAllMovies_shouldReturnAllMovies() {
        // Arrange
        Movie movie2 = new Movie("The Matrix", "Wachowski", 1999, "Sci-Fi");
        List<Movie> expectedMovies = Arrays.asList(testMovie, movie2);
        when(movieRepository.findAll()).thenReturn(expectedMovies);
        
        // Act
        List<Movie> actualMovies = movieService.getAllMovies();
        
        // Assert
        assertEquals(2, actualMovies.size());
        assertEquals(expectedMovies, actualMovies);
        verify(movieRepository, times(1)).findAll();
    }
    
    @Test
    void getMovieById_whenMovieExists_shouldReturnMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        
        // Act
        Movie foundMovie = movieService.getMovieById(1L);
        
        // Assert
        assertNotNull(foundMovie);
        assertEquals("Inception", foundMovie.getTitle());
        assertEquals("Christopher Nolan", foundMovie.getDirector());
        verify(movieRepository, times(1)).findById(1L);
    }
    
    @Test
    void getMovieById_whenMovieDoesNotExist_shouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> movieService.getMovieById(999L)
        );
        assertTrue(exception.getMessage().contains("Movie not found"));
        verify(movieRepository, times(1)).findById(999L);
    }
    
    @Test
    void createMovie_withValidData_shouldSaveAndReturnMovie() {
        // Arrange
        Movie newMovie = new Movie("Interstellar", "Christopher Nolan", 2014, "Sci-Fi");
        when(movieRepository.save(any(Movie.class))).thenReturn(newMovie);
        
        // Act
        Movie savedMovie = movieService.createMovie(newMovie);
        
        // Assert
        assertNotNull(savedMovie);
        assertEquals("Interstellar", savedMovie.getTitle());
        verify(movieRepository, times(1)).save(any(Movie.class));
    }
    
    @Test
    void createMovie_withInvalidYear_shouldThrowException() {
        // Arrange
        Movie invalidMovie = new Movie("Test", "Director", 1800, "Drama");
        
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> movieService.createMovie(invalidMovie)
        );
        assertTrue(exception.getMessage().contains("Release year"));
        verify(movieRepository, never()).save(any(Movie.class));
    }
    
    @Test
    void createMovie_withEmptyTitle_shouldThrowException() {
        // Arrange
        Movie invalidMovie = new Movie("", "Director", 2020, "Drama");
        
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> movieService.createMovie(invalidMovie)
        );
        assertTrue(exception.getMessage().contains("title"));
        verify(movieRepository, never()).save(any(Movie.class));
    }
    
    @Test
    void updateMovie_whenMovieExists_shouldUpdateAndReturn() {
        // Arrange
        Movie updatedDetails = new Movie("Inception Updated", "Nolan", 2010, "Thriller");
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);
        
        // Act
        Movie result = movieService.updateMovie(1L, updatedDetails);
        
        // Assert
        assertNotNull(result);
        assertEquals("Inception Updated", result.getTitle());
        verify(movieRepository, times(1)).save(any(Movie.class));
    }
    
    @Test
    void deleteMovie_whenMovieExists_shouldDeleteMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        doNothing().when(movieRepository).delete(testMovie);
        
        // Act
        movieService.deleteMovie(1L);
        
        // Assert
        verify(movieRepository, times(1)).delete(testMovie);
    }
    
    @Test
    void searchMoviesByTitle_shouldReturnMatchingMovies() {
        // Arrange
        List<Movie> expectedMovies = Arrays.asList(testMovie);
        when(movieRepository.findByTitleContainingIgnoreCase("Inception"))
            .thenReturn(expectedMovies);
        
        // Act
        List<Movie> results = movieService.searchMoviesByTitle("Inception");
        
        // Assert
        assertEquals(1, results.size());
        assertEquals("Inception", results.get(0).getTitle());
        verify(movieRepository, times(1)).findByTitleContainingIgnoreCase("Inception");
    }
}