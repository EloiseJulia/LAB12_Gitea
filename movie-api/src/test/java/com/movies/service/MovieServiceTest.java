package com.movies.service;

import com.movies.entity.Movie;
import com.movies.repository.MovieRepository;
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
class MovieServiceTest {
    
    @Mock
    private MovieRepository movieRepository;
    
    @InjectMocks
    private MovieService movieService;
    
    private Movie testMovie;
    
    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("The Matrix");
        testMovie.setDirector("Wachowski Brothers");
        testMovie.setReleaseDate(LocalDate.of(1999, 3, 31));
        testMovie.setDescription("A computer hacker learns about the true nature of reality");
    }
    
    @Test
    void testGetAllMovies_ShouldReturnListOfMovies() {
        // Arrange
        List<Movie> movies = Arrays.asList(testMovie);
        when(movieRepository.findAll()).thenReturn(movies);
        
        // Act
        List<Movie> result = movieService.getAllMovies();
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("The Matrix", result.get(0).getTitle());
        verify(movieRepository, times(1)).findAll();
    }
    
    @Test
    void testGetMovieById_WhenMovieExists_ShouldReturnMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        
        // Act
        Optional<Movie> result = movieService.getMovieById(1L);
        
        // Assert
        assertTrue(result.isPresent());
        assertEquals("The Matrix", result.get().getTitle());
        verify(movieRepository, times(1)).findById(1L);
    }
    
    @Test
    void testGetMovieById_WhenMovieNotExists_ShouldReturnEmpty() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act
        Optional<Movie> result = movieService.getMovieById(999L);
        
        // Assert
        assertFalse(result.isPresent());
        verify(movieRepository, times(1)).findById(999L);
    }
    
    @Test
    void testCreateMovie_WithValidData_ShouldSaveAndReturnMovie() {
        // Arrange
        Movie newMovie = new Movie("Inception", "Christopher Nolan", 
                LocalDate.of(2010, 7, 16), "A mind-bending thriller");
        when(movieRepository.save(any(Movie.class))).thenReturn(newMovie);
        
        // Act
        Movie result = movieService.createMovie(newMovie);
        
        // Assert
        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
        verify(movieRepository, times(1)).save(newMovie);
    }
    
    @Test
    void testCreateMovie_WithEmptyTitle_ShouldThrowException() {
        // Arrange
        Movie invalidMovie = new Movie();
        invalidMovie.setTitle("");
        invalidMovie.setDirector("Director");
        invalidMovie.setReleaseDate(LocalDate.now());
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            movieService.createMovie(invalidMovie);
        });
        verify(movieRepository, never()).save(any());
    }
    
    @Test
    void testCreateMovie_WithNullTitle_ShouldThrowException() {
        // Arrange
        Movie invalidMovie = new Movie();
        invalidMovie.setTitle(null);
        invalidMovie.setDirector("Director");
        invalidMovie.setReleaseDate(LocalDate.now());
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            movieService.createMovie(invalidMovie);
        });
        verify(movieRepository, never()).save(any());
    }
    
    @Test
    void testUpdateMovie_WhenMovieExists_ShouldUpdateAndReturnMovie() {
        // Arrange
        Movie updatedDetails = new Movie();
        updatedDetails.setTitle("The Matrix Reloaded");
        updatedDetails.setDescription("Updated description");
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);
        
        // Act
        Movie result = movieService.updateMovie(1L, updatedDetails);
        
        // Assert
        assertNotNull(result);
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, times(1)).save(any(Movie.class));
    }
    
    @Test
    void testUpdateMovie_WhenMovieNotExists_ShouldThrowException() {
        // Arrange
        Movie updatedDetails = new Movie();
        updatedDetails.setTitle("New Title");
        
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            movieService.updateMovie(999L, updatedDetails);
        });
        verify(movieRepository, never()).save(any());
    }
    
    @Test
    void testDeleteMovie_WhenMovieExists_ShouldDeleteMovie() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        doNothing().when(movieRepository).deleteById(1L);
        
        // Act
        movieService.deleteMovie(1L);
        
        // Assert
        verify(movieRepository, times(1)).existsById(1L);
        verify(movieRepository, times(1)).deleteById(1L);
    }
    
    @Test
    void testDeleteMovie_WhenMovieNotExists_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            movieService.deleteMovie(999L);
        });
        verify(movieRepository, never()).deleteById(any());
    }
    
    @Test
    void testSearchMoviesByTitle_ShouldReturnMatchingMovies() {
        // Arrange
        List<Movie> movies = Arrays.asList(testMovie);
        when(movieRepository.findByTitleContainingIgnoreCase("matrix")).thenReturn(movies);
        
        // Act
        List<Movie> result = movieService.searchMoviesByTitle("matrix");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(movieRepository, times(1)).findByTitleContainingIgnoreCase("matrix");
    }
}

