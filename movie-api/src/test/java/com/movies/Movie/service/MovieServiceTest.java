package com.movies.Movie.service;

import com.movies.Movie.dto.MovieResponse;
import com.movies.Movie.exception.MovieNotFoundException;
import com.movies.Movie.model.Movie;
import com.movies.Movie.repository.MovieRepository;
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
        movie1 = new Movie(1L, "Inception", "Sci-Fi", 2010, List.of());
        movie2 = new Movie(2L, "The Shawshank Redemption", "Drama", 1994, List.of());
    }

    @Test
    void createMovie_ShouldReturnCreatedMovieResponse() {
        // Arrange
        when(movieRepository.save(any(Movie.class))).thenReturn(movie1);

        // Act
        MovieResponse result = movieService.createMovie(movie1);

        // Assert
        assertNotNull(result);
        assertEquals(movie1.getId(), result.getId());
        assertEquals(movie1.getTitle(), result.getTitle());
        assertEquals(0.0, result.getAverageRating());
        verify(movieRepository, times(1)).save(movie1);
    }

    @Test
    void getAllMovies_ShouldReturnListOfMovieResponses() {
        // Arrange
        when(movieRepository.findAll()).thenReturn(Arrays.asList(movie1, movie2));

        // Act
        List<MovieResponse> results = movieService.getAllMovies();

        // Assert
        assertNotNull(results);
        assertEquals(2, results.size());
        assertEquals("Inception", results.get(0).getTitle());
        assertEquals("The Shawshank Redemption", results.get(1).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    void getMovieById_WhenMovieExists_ShouldReturnMovieResponse() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));

        // Act
        MovieResponse result = movieService.getMovieById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Sci-Fi", result.getGenre());
        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    void getMovieById_WhenMovieDoesNotExist_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
                MovieNotFoundException.class,
                () -> movieService.getMovieById(99L)
        );
        assertEquals("Movie with ID 99 not found", exception.getMessage());
        verify(movieRepository, times(1)).findById(99L);
    }

    @Test
    void getMoviesByGenre_ShouldReturnFilteredMovies() {
        // Arrange
        when(movieRepository.findByGenre("Drama")).thenReturn(List.of(movie2));

        // Act
        List<MovieResponse> results = movieService.getMoviesByGenre("Drama");

        // Assert
        assertEquals(1, results.size());
        assertEquals("The Shawshank Redemption", results.get(0).getTitle());
        verify(movieRepository, times(1)).findByGenre("Drama");
    }
}