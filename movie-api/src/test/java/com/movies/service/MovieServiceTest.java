package com.movies.service;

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
        testMovie = new Movie("The Matrix", "Wachowski Brothers", 
                LocalDate.of(1999, 3, 31), 136);
        testMovie.setId(1L);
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
    void testGetMovieById_WhenMovieDoesNotExist_ShouldReturnEmpty() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Movie> result = movieService.getMovieById(999L);

        // Assert
        assertFalse(result.isPresent());
        verify(movieRepository, times(1)).findById(999L);
    }

    @Test
    void testCreateMovie_ShouldSaveAndReturnMovie() {
        // Arrange
        Movie newMovie = new Movie("Inception", "Christopher Nolan", 
                LocalDate.of(2010, 7, 16), 148);
        when(movieRepository.save(any(Movie.class))).thenReturn(newMovie);

        // Act
        Movie result = movieService.createMovie(newMovie);

        // Assert
        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
        verify(movieRepository, times(1)).save(newMovie);
    }

    @Test
    void testUpdateMovie_WhenMovieExists_ShouldUpdateAndReturnMovie() {
        // Arrange
        Movie updatedDetails = new Movie("The Matrix Reloaded", "Wachowski Brothers", 
                LocalDate.of(2003, 5, 15), 138);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);

        // Act
        Movie result = movieService.updateMovie(1L, updatedDetails);

        // Assert
        assertNotNull(result);
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, times(1)).save(testMovie);
    }

    @Test
    void testUpdateMovie_WhenMovieDoesNotExist_ShouldThrowException() {
        // Arrange
        Movie updatedDetails = new Movie("New Title", "New Director", 
                LocalDate.now(), 120);
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            movieService.updateMovie(999L, updatedDetails);
        });
        verify(movieRepository, times(1)).findById(999L);
        verify(movieRepository, never()).save(any());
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
    void testDeleteMovie_WhenMovieDoesNotExist_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            movieService.deleteMovie(999L);
        });
        verify(movieRepository, times(1)).findById(999L);
        verify(movieRepository, never()).delete(any());
    }

    @Test
    void testGetMoviesByDirector_ShouldReturnFilteredMovies() {
        // Arrange
        List<Movie> movies = Arrays.asList(testMovie);
        when(movieRepository.findByDirector("Wachowski Brothers")).thenReturn(movies);

        // Act
        List<Movie> result = movieService.getMoviesByDirector("Wachowski Brothers");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Wachowski Brothers", result.get(0).getDirector());
        verify(movieRepository, times(1)).findByDirector("Wachowski Brothers");
    }
}

