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

    private Movie testMovie;

    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Test Movie");
        testMovie.setReleaseYear(2023);
    }

    @Test
    void getAllMovies_ShouldReturnMovieList() {
        // Arrange
        when(movieRepository.findAll()).thenReturn(List.of(testMovie));

        // Act
        List<Movie> movies = movieService.getAllMovies();

        // Assert
        assertEquals(1, movies.size());
        assertEquals("Test Movie", movies.get(0).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    void getMovieById_ExistingId_ShouldReturnMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act
        Movie movie = movieService.getMovieById(1L);

        // Assert
        assertNotNull(movie);
        assertEquals(1L, movie.getId());
        assertEquals("Test Movie", movie.getTitle());
    }

    @Test
    void getMovieById_NonExistingId_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(99L));
    }

    @Test
    void createMovie_ShouldSaveAndReturnMovie() {
        // Arrange
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);

        // Act
        Movie createdMovie = movieService.createMovie(testMovie);

        // Assert
        assertNotNull(createdMovie);
        assertEquals("Test Movie", createdMovie.getTitle());
        verify(movieRepository, times(1)).save(testMovie);
    }
}