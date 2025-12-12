package com.movies.movie_api.service;

import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.service.impl.MovieServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.ArrayList;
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
    private MovieServiceImpl movieService;

    private Movie testMovie;

    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Inception");
        testMovie.setReleaseYear(2010);
        testMovie.setRatings(new ArrayList<>());
    }

    @Test
    void getAllMovies_ShouldReturnAllMovies() {
        // Arrange
        List<Movie> movies = new ArrayList<>();
        movies.add(testMovie);
        when(movieRepository.findAll()).thenReturn(movies);

        // Act
        List<Movie> result = movieService.getAllMovies();

        // Assert
        assertEquals(1, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act
        Movie result = movieService.getMovieById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Inception", result.getTitle());
        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    void getMovieById_WithInvalidId_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            movieService.getMovieById(99L);
        });

        assertEquals("Movie not found with id: 99", exception.getMessage());
        verify(movieRepository, times(1)).findById(99L);
    }

    @Test
    void createMovie_WithUniqueTitle_ShouldSaveMovie() {
        // Arrange
        when(movieRepository.existsByTitle("Inception")).thenReturn(false);
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);

        // Act
        Movie result = movieService.createMovie(testMovie);

        // Assert
        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
        verify(movieRepository, times(1)).existsByTitle("Inception");
        verify(movieRepository, times(1)).save(testMovie);
    }

    @Test
    void createMovie_WithDuplicateTitle_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsByTitle("Inception")).thenReturn(true);

        // Act & Assert
        DataIntegrityViolationException exception = assertThrows(DataIntegrityViolationException.class, () -> {
            movieService.createMovie(testMovie);
        });

        assertEquals("Movie with title 'Inception' already exists", exception.getMessage());
        verify(movieRepository, times(1)).existsByTitle("Inception");
        verify(movieRepository, never()).save(any(Movie.class));
    }

    @Test
    void deleteMovie_WithValidId_ShouldDeleteMovie() {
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
    void deleteMovie_WithInvalidId_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            movieService.deleteMovie(99L);
        });

        assertEquals("Movie not found with id: 99", exception.getMessage());
        verify(movieRepository, times(1)).existsById(99L);
        verify(movieRepository, never()).deleteById(anyLong());
    }
}