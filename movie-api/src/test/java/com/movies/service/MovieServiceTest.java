package com.movies.service;

import com.movies.exception.ResourceNotFoundException;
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

    private Movie movie1;
    private Movie movie2;

    @BeforeEach
    void setUp() {
        movie1 = Movie.builder()
                .id(1L)
                .title("Inception")
                .director("Christopher Nolan")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .build();

        movie2 = Movie.builder()
                .id(2L)
                .title("The Matrix")
                .director("The Wachowskis")
                .releaseDate(LocalDate.of(1999, 3, 31))
                .build();
    }

    @Test
    void getAllMovies_ShouldReturnAllMovies() {
        // Arrange
        List<Movie> movies = Arrays.asList(movie1, movie2);
        when(movieRepository.findAll()).thenReturn(movies);

        // Act
        List<Movie> result = movieService.getAllMovies();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        assertEquals("The Matrix", result.get(1).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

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

    @Test
    void getMovieById_WithInvalidId_ShouldThrowResourceNotFoundException() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> movieService.getMovieById(99L)
        );
        assertEquals("Movie not found with id: 99", exception.getMessage());
        verify(movieRepository, times(1)).findById(99L);
    }

    @Test
    void createMovie_ShouldSaveAndReturnMovie() {
        // Arrange
        Movie newMovie = Movie.builder()
                .title("Interstellar")
                .director("Christopher Nolan")
                .releaseDate(LocalDate.of(2014, 11, 7))
                .build();

        Movie savedMovie = Movie.builder()
                .id(3L)
                .title("Interstellar")
                .director("Christopher Nolan")
                .releaseDate(LocalDate.of(2014, 11, 7))
                .build();

        when(movieRepository.save(any(Movie.class))).thenReturn(savedMovie);

        // Act
        Movie result = movieService.createMovie(newMovie);

        // Assert
        assertNotNull(result);
        assertEquals(3L, result.getId());
        assertEquals("Interstellar", result.getTitle());
        verify(movieRepository, times(1)).save(newMovie);
    }

    @Test
    void updateMovie_WithValidId_ShouldUpdateAndReturnMovie() {
        // Arrange
        Movie updatedDetails = Movie.builder()
                .title("Inception Updated")
                .director("Christopher Nolan Updated")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .build();

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));
        when(movieRepository.save(any(Movie.class))).thenReturn(movie1);

        // Act
        Movie result = movieService.updateMovie(1L, updatedDetails);

        // Assert
        assertNotNull(result);
        assertEquals("Inception Updated", result.getTitle());
        assertEquals("Christopher Nolan Updated", result.getDirector());
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, times(1)).save(movie1);
    }

    @Test
    void deleteMovie_WithValidId_ShouldDeleteMovie() {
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
    void searchMoviesByTitle_ShouldReturnMatchingMovies() {
        // Arrange
        List<Movie> movies = Arrays.asList(movie1);
        when(movieRepository.findByTitleContainingIgnoreCase("inception")).thenReturn(movies);

        // Act
        List<Movie> result = movieService.searchMoviesByTitle("inception");

        // Assert
        assertEquals(1, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        verify(movieRepository, times(1)).findByTitleContainingIgnoreCase("inception");
    }

    @Test
    void searchMoviesByTitle_WithNoMatches_ShouldReturnEmptyList() {
        // Arrange
        when(movieRepository.findByTitleContainingIgnoreCase("nonexistent")).thenReturn(Arrays.asList());

        // Act
        List<Movie> result = movieService.searchMoviesByTitle("nonexistent");

        // Assert
        assertTrue(result.isEmpty());
        verify(movieRepository, times(1)).findByTitleContainingIgnoreCase("nonexistent");
    }
}
