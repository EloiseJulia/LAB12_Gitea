package com.movie.movie-api.service;

import com.movie.movieapi.model.Movie;
import com.movie.movie-api.exception.ResourceNotFoundException;
import com.movie.movie-api.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
@DisplayName("Movie Service Tests")
public class MovieServiceTest {
    
    @Mock
    private MovieRepository movieRepository;
    
    @InjectMocks
    private MovieService movieService;
    
    private Movie movie1;
    private Movie movie2;
    
    @BeforeEach
    void setUp() {
        // Create test movies
        movie1 = new Movie();
        movie1.setId(1L);
        movie1.setTitle("The Shawshank Redemption");
        movie1.setDirector("Frank Darabont");
        movie1.setReleaseYear(1994);
        movie1.setGenre("Drama");
        movie1.setDuration(142);
        
        movie2 = new Movie();
        movie2.setId(2L);
        movie2.setTitle("The Godfather");
        movie2.setDirector("Francis Ford Coppola");
        movie2.setReleaseYear(1972);
        movie2.setGenre("Crime");
        movie2.setDuration(175);
    }
    
    @Test
    @DisplayName("Should return all movies")
    void testGetAllMovies() {
        // Arrange
        List<Movie> movies = Arrays.asList(movie1, movie2);
        when(movieRepository.findAll()).thenReturn(movies);
        
        // Act
        List<Movie> result = movieService.getAllMovies();
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("The Shawshank Redemption", result.get(0).getTitle());
        assertEquals("The Godfather", result.get(1).getTitle());
        verify(movieRepository, times(1)).findAll();
    }
    
    @Test
    @DisplayName("Should return movie when valid id is given")
    void testGetMovieById_Success() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));
        
        // Act
        Movie result = movieService.getMovieById(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("The Shawshank Redemption", result.getTitle());
        assertEquals("Frank Darabont", result.getDirector());
        verify(movieRepository, times(1)).findById(1L);
    }
    
    @Test
    @DisplayName("Should throw exception when movie not found")
    void testGetMovieById_NotFound() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());
        
        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> movieService.getMovieById(99L)
        );
        
        assertEquals("Movie not found with id: '99'", exception.getMessage());
        verify(movieRepository, times(1)).findById(99L);
    }
    
    @Test
    @DisplayName("Should create and save movie")
    void testCreateMovie() {
        // Arrange
        Movie newMovie = new Movie();
        newMovie.setTitle("New Movie");
        newMovie.setDirector("New Director");
        newMovie.setReleaseYear(2024);
        
        when(movieRepository.save(any(Movie.class))).thenReturn(newMovie);
        
        // Act
        Movie result = movieService.createMovie(newMovie);
        
        // Assert
        assertNotNull(result);
        assertEquals("New Movie", result.getTitle());
        assertEquals("New Director", result.getDirector());
        assertEquals(2024, result.getReleaseYear());
        verify(movieRepository, times(1)).save(newMovie);
    }
    
    @Test
    @DisplayName("Should update existing movie")
    void testUpdateMovie() {
        // Arrange
        Movie updatedDetails = new Movie();
        updatedDetails.setTitle("Updated Title");
        updatedDetails.setDirector("Updated Director");
        updatedDetails.setReleaseYear(2025);
        updatedDetails.setGenre("Action");
        updatedDetails.setDuration(120);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));
        when(movieRepository.save(any(Movie.class))).thenReturn(movie1);
        
        // Act
        Movie result = movieService.updateMovie(1L, updatedDetails);
        
        // Assert
        assertNotNull(result);
        assertEquals("Updated Title", result.getTitle());
        assertEquals("Updated Director", result.getDirector());
        assertEquals(2025, result.getReleaseYear());
        assertEquals("Action", result.getGenre());
        assertEquals(120, result.getDuration());
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, times(1)).save(movie1);
    }
    
    @Test
    @DisplayName("Should delete movie when exists")
    void testDeleteMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));
        doNothing().when(movieRepository).delete(movie1);
        
        // Act
        movieService.deleteMovie(1L);
        
        // Assert
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, times(1)).delete(movie1);
    }
    
    @Test
    @DisplayName("Should search movies by title")
    void testSearchMoviesByTitle() {
        // Arrange
        List<Movie> allMovies = Arrays.asList(movie1, movie2);
        when(movieRepository.findAll()).thenReturn(allMovies);
        
        // Act
        List<Movie> result = movieService.searchMoviesByTitle("godfather");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("The Godfather", result.get(0).getTitle());
        verify(movieRepository, times(1)).findAll();
    }
    
    @Test
    @DisplayName("Should return empty list when no matching title found")
    void testSearchMoviesByTitle_NotFound() {
        // Arrange
        List<Movie> allMovies = Arrays.asList(movie1, movie2);
        when(movieRepository.findAll()).thenReturn(allMovies);
        
        // Act
        List<Movie> result = movieService.searchMoviesByTitle("nonexistent");
        
        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(movieRepository, times(1)).findAll();
    }
}