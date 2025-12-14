package com.movies.service;

import com.movies.entity.Movie;
import com.movies.exception.MovieNotFoundException;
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
    void getAllMovies_ShouldReturnAllMovies() {
        // Arrange
        Movie movie2 = new Movie();
        movie2.setId(2L);
        movie2.setTitle("Inception");
        movie2.setDirector("Christopher Nolan");
        movie2.setReleaseDate(LocalDate.of(2010, 7, 16));
        movie2.setDuration(148);

        List<Movie> movies = Arrays.asList(testMovie, movie2);
        when(movieRepository.findAll()).thenReturn(movies);

        // Act
        List<Movie> result = movieService.getAllMovies();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("The Matrix", result.get(0).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    void getMovieById_WhenMovieExists_ShouldReturnMovie() {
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
    void getMovieById_WhenMovieNotExists_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(999L));
        verify(movieRepository, times(1)).findById(999L);
    }

    @Test
    void createMovie_ShouldSaveAndReturnMovie() {
        // Arrange
        Movie newMovie = new Movie();
        newMovie.setTitle("Interstellar");
        newMovie.setDirector("Christopher Nolan");
        newMovie.setReleaseDate(LocalDate.of(2014, 11, 7));
        newMovie.setDuration(169);

        when(movieRepository.save(any(Movie.class))).thenReturn(newMovie);

        // Act
        Movie result = movieService.createMovie(newMovie);

        // Assert
        assertNotNull(result);
        assertEquals("Interstellar", result.getTitle());
        verify(movieRepository, times(1)).save(newMovie);
    }

    @Test
    void updateMovie_WhenMovieExists_ShouldUpdateAndReturnMovie() {
        // Arrange
        Movie updatedDetails = new Movie();
        updatedDetails.setTitle("The Matrix Reloaded");
        updatedDetails.setDirector("Wachowski Brothers");
        updatedDetails.setReleaseDate(LocalDate.of(2003, 5, 15));
        updatedDetails.setDuration(138);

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
    void deleteMovie_WhenMovieExists_ShouldDeleteMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        doNothing().when(movieRepository).delete(any(Movie.class));

        // Act
        movieService.deleteMovie(1L);

        // Assert
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, times(1)).delete(testMovie);
    }

    @Test
    void movieExists_ShouldReturnTrueWhenMovieExists() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);

        // Act
        boolean result = movieService.movieExists(1L);

        // Assert
        assertTrue(result);
        verify(movieRepository, times(1)).existsById(1L);
    }
}

