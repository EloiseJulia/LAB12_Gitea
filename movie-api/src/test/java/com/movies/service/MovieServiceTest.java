package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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

/**
 * Unit tests for MovieService.
 * Uses Mockito to mock MovieRepository.
 */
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
    @DisplayName("Should return all movies successfully")
    void getAllMovies_ShouldReturnAllMovies() {
        // Arrange
        Movie movie2 = new Movie("The Dark Knight", "Christopher Nolan", 2008, "Action");
        movie2.setId(2L);
        List<Movie> movies = Arrays.asList(testMovie, movie2);
        when(movieRepository.findAll()).thenReturn(movies);

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        assertEquals("The Dark Knight", result.get(1).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no movies exist")
    void getAllMovies_ShouldReturnEmptyListWhenNoMovies() {
        // Arrange
        when(movieRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertTrue(result.isEmpty());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return movie by ID successfully")
    void getMovieById_ShouldReturnMovieWhenExists() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act
        MovieResponse result = movieService.getMovieById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
        assertEquals("Christopher Nolan", result.getDirector());
        assertEquals(2010, result.getReleaseYear());
        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when movie ID does not exist")
    void getMovieById_ShouldThrowExceptionWhenNotFound() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
                MovieNotFoundException.class,
                () -> movieService.getMovieById(999L)
        );
        assertTrue(exception.getMessage().contains("999"));
        verify(movieRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when movie ID is null")
    void getMovieById_ShouldThrowExceptionWhenIdIsNull() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> movieService.getMovieById(null)
        );
        assertEquals("Movie ID cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should calculate average rating correctly")
    void getAverageRating_ShouldCalculateCorrectAverage() {
        // Arrange
        Rating rating1 = new Rating(testMovie, "User1", 5, "Great!");
        Rating rating2 = new Rating(testMovie, "User2", 3, "Good");
        Rating rating3 = new Rating(testMovie, "User3", 4, "Nice");
        testMovie.setRatings(Arrays.asList(rating1, rating2, rating3));
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act
        Double result = movieService.getAverageRating(1L);

        // Assert
        assertNotNull(result);
        assertEquals(4.0, result); // (5+3+4)/3 = 4.0
    }

    @Test
    @DisplayName("Should return null average when movie has no ratings")
    void getAverageRating_ShouldReturnNullWhenNoRatings() {
        // Arrange
        testMovie.setRatings(Collections.emptyList());
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act
        Double result = movieService.getAverageRating(1L);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("Should delete movie successfully")
    void deleteMovie_ShouldDeleteMovieWhenExists() {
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
    @DisplayName("Should throw exception when deleting non-existent movie")
    void deleteMovie_ShouldThrowExceptionWhenNotFound() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                MovieNotFoundException.class,
                () -> movieService.deleteMovie(999L)
        );
        verify(movieRepository, never()).delete(any());
    }
}

