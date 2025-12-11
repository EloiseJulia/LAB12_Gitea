package com.movies.service;

import com.movies.model.Movie;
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
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie movie1;
    private Movie movie2;

    @BeforeEach
    void setUp() {
        movie1 = new Movie("Inception", "Christopher Nolan", 2010, 
            "A thief who steals corporate secrets through dream-sharing technology.");
        movie1.setId(1L);
        
        movie2 = new Movie("Interstellar", "Christopher Nolan", 2014,
            "A team of explorers travel through a wormhole in space.");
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
        assertEquals("Inception", result.get(0).getTitle());
        assertEquals("Interstellar", result.get(1).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    void testGetMovieById_Found() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));

        // Act
        Optional<Movie> result = movieService.getMovieById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Inception", result.get().getTitle());
        assertEquals("Christopher Nolan", result.get().getDirector());
        assertEquals(2010, result.get().getReleaseYear());
        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    void testGetMovieById_NotFound() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        Optional<Movie> result = movieService.getMovieById(99L);

        // Assert
        assertFalse(result.isPresent());
        verify(movieRepository, times(1)).findById(99L);
    }

    @Test
    void testCreateMovie_Success() {
        // Arrange
        Movie newMovie = new Movie("The Matrix", "The Wachowskis", 1999,
            "A computer hacker learns about the true nature of reality.");
        when(movieRepository.save(any(Movie.class))).thenReturn(newMovie);

        // Act
        Movie result = movieService.createMovie(newMovie);

        // Assert
        assertNotNull(result);
        assertEquals("The Matrix", result.getTitle());
        assertEquals("The Wachowskis", result.getDirector());
        assertEquals(1999, result.getReleaseYear());
        verify(movieRepository, times(1)).save(newMovie);
    }

    @Test
    void testCreateMovie_InvalidTitle_ThrowsException() {
        // Arrange
        Movie invalidMovie = new Movie("", "Director", 2023, "Description");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.createMovie(invalidMovie));
        assertEquals("Movie title is required", exception.getMessage());
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testCreateMovie_InvalidYear_ThrowsException() {
        // Arrange
        Movie invalidMovie = new Movie("Title", "Director", 1800, "Description");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.createMovie(invalidMovie));
        assertEquals("Release year must be between 1888 and 2100", exception.getMessage());
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testCreateMovie_YearBoundary_1887_ThrowsException() {
        // Arrange
        Movie invalidMovie = new Movie("Title", "Director", 1887, "Description");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.createMovie(invalidMovie));
        assertEquals("Release year must be between 1888 and 2100", exception.getMessage());
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testCreateMovie_YearBoundary_1888_Success() {
        // Arrange
        Movie validMovie = new Movie("Title", "Director", 1888, "Description");
        when(movieRepository.save(any(Movie.class))).thenReturn(validMovie);

        // Act
        Movie result = movieService.createMovie(validMovie);

        // Assert
        assertNotNull(result);
        assertEquals(1888, result.getReleaseYear());
        verify(movieRepository, times(1)).save(validMovie);
    }

    @Test
    void testCreateMovie_YearBoundary_2100_Success() {
        // Arrange
        Movie validMovie = new Movie("Title", "Director", 2100, "Description");
        when(movieRepository.save(any(Movie.class))).thenReturn(validMovie);

        // Act
        Movie result = movieService.createMovie(validMovie);

        // Assert
        assertNotNull(result);
        assertEquals(2100, result.getReleaseYear());
        verify(movieRepository, times(1)).save(validMovie);
    }

    @Test
    void testCreateMovie_YearBoundary_2101_ThrowsException() {
        // Arrange
        Movie invalidMovie = new Movie("Title", "Director", 2101, "Description");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.createMovie(invalidMovie));
        assertEquals("Release year must be between 1888 and 2100", exception.getMessage());
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testCreateMovie_NullDirector_ThrowsException() {
        // Arrange
        Movie invalidMovie = new Movie("Title", null, 2023, "Description");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.createMovie(invalidMovie));
        assertEquals("Movie director is required", exception.getMessage());
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testCreateMovie_EmptyDirector_ThrowsException() {
        // Arrange
        Movie invalidMovie = new Movie("Title", "", 2023, "Description");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.createMovie(invalidMovie));
        assertEquals("Movie director is required", exception.getMessage());
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testCreateMovie_WhitespaceDirector_ThrowsException() {
        // Arrange
        Movie invalidMovie = new Movie("Title", "   ", 2023, "Description");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.createMovie(invalidMovie));
        assertEquals("Movie director is required", exception.getMessage());
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testCreateMovie_NullReleaseYear_ThrowsException() {
        // Arrange
        Movie invalidMovie = new Movie("Title", "Director", null, "Description");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.createMovie(invalidMovie));
        assertEquals("Movie release year is required", exception.getMessage());
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testCreateMovie_WhitespaceTitle_ThrowsException() {
        // Arrange
        Movie invalidMovie = new Movie("   ", "Director", 2023, "Description");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.createMovie(invalidMovie));
        assertEquals("Movie title is required", exception.getMessage());
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testUpdateMovie_Success() {
        // Arrange
        Movie updatedDetails = new Movie("Inception Updated", "Christopher Nolan Updated", 2011,
            "Updated description");
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));
        when(movieRepository.save(any(Movie.class))).thenReturn(movie1);

        // Act
        Movie result = movieService.updateMovie(1L, updatedDetails);

        // Assert
        assertNotNull(result);
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, times(1)).save(movie1);
    }

    @Test
    void testUpdateMovie_NotFound_ThrowsException() {
        // Arrange
        Movie updatedDetails = new Movie("Updated", "Director", 2024, "Description");
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> movieService.updateMovie(99L, updatedDetails));
        assertEquals("Movie not found with id: 99", exception.getMessage());
        verify(movieRepository, times(1)).findById(99L);
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testDeleteMovie_Success() {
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
    void testDeleteMovie_NotFound_ThrowsException() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> movieService.deleteMovie(99L));
        assertEquals("Movie not found with id: 99", exception.getMessage());
        verify(movieRepository, times(1)).findById(99L);
        verify(movieRepository, never()).delete(any());
    }

    @Test
    void testSearchMoviesByTitle_Success() {
        // Arrange
        List<Movie> movies = Arrays.asList(movie1);
        when(movieRepository.findByTitleContainingIgnoreCase("Inception")).thenReturn(movies);

        // Act
        List<Movie> result = movieService.searchMoviesByTitle("Inception");

        // Assert
        assertEquals(1, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        verify(movieRepository, times(1)).findByTitleContainingIgnoreCase("Inception");
    }

    @Test
    void testSearchMoviesByDirector_Success() {
        // Arrange
        List<Movie> movies = Arrays.asList(movie1, movie2);
        when(movieRepository.findByDirectorContainingIgnoreCase("Nolan")).thenReturn(movies);

        // Act
        List<Movie> result = movieService.searchMoviesByDirector("Nolan");

        // Assert
        assertEquals(2, result.size());
        verify(movieRepository, times(1)).findByDirectorContainingIgnoreCase("Nolan");
    }

    @Test
    void testSearchMoviesByKeyword_Success() {
        // Arrange
        List<Movie> movies = Arrays.asList(movie1);
        when(movieRepository.searchByKeyword("Inception")).thenReturn(movies);

        // Act
        List<Movie> result = movieService.searchMoviesByKeyword("Inception");

        // Assert
        assertEquals(1, result.size());
        verify(movieRepository, times(1)).searchByKeyword("Inception");
    }

    @Test
    void testGetMoviesByYearRange_Success() {
        // Arrange
        List<Movie> movies = Arrays.asList(movie1, movie2);
        when(movieRepository.findByReleaseYearBetween(2000, 2020)).thenReturn(movies);

        // Act
        List<Movie> result = movieService.getMoviesByYearRange(2000, 2020);

        // Assert
        assertEquals(2, result.size());
        verify(movieRepository, times(1)).findByReleaseYearBetween(2000, 2020);
    }

    @Test
    void testGetMoviesByYearRange_InvalidRange_ThrowsException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.getMoviesByYearRange(2020, 2000));
        assertEquals("Start year must be less than or equal to end year", exception.getMessage());
        verify(movieRepository, never()).findByReleaseYearBetween(anyInt(), anyInt());
    }
}
