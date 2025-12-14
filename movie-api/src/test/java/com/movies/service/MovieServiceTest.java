package com.movies.service;

import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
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
        testMovie.setDuration(136);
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
        Movie result = movieService.getMovieById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("The Matrix", result.getTitle());
        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    void testGetMovieById_WhenMovieDoesNotExist_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(999L);
        });
        verify(movieRepository, times(1)).findById(999L);
    }

    @Test
    void testCreateMovie_WithValidData_ShouldSaveAndReturnMovie() {
        // Arrange
        Movie newMovie = new Movie();
        newMovie.setTitle("Inception");
        newMovie.setDirector("Christopher Nolan");
        newMovie.setReleaseDate(LocalDate.of(2010, 7, 16));
        newMovie.setDuration(148);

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

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            movieService.createMovie(invalidMovie);
        });
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testCreateMovie_WithNegativeDuration_ShouldThrowException() {
        // Arrange
        Movie invalidMovie = new Movie();
        invalidMovie.setTitle("Valid Title");
        invalidMovie.setDuration(-10);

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
        updatedDetails.setDuration(138);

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
    void testDeleteMovie_WhenMovieExists_ShouldDeleteMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        doNothing().when(movieRepository).delete(testMovie);

        // Act
        movieService.deleteMovie(1L);

        // Assert
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, times(1)).delete(testMovie);
    }

    @Test
    void testSearchMoviesByTitle_WithValidTitle_ShouldReturnMatchingMovies() {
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

    @Test
    void testSearchMoviesByTitle_WithEmptyTitle_ShouldThrowException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            movieService.searchMoviesByTitle("");
        });
        verify(movieRepository, never()).findByTitleContainingIgnoreCase(anyString());
    }
}

