package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void testGetAllMovies() {
        // Arrange
        Movie movie = new Movie("Test Movie", "Director", 2023, "Genre");
        when(movieRepository.findAll()).thenReturn(List.of(movie));

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertEquals(1, result.size());
        assertEquals("Test Movie", result.get(0).getTitle());
    }

    @Test
    void testGetMovieById_Success() {
        // Arrange
        Movie movie = new Movie("Test Movie", "Director", 2023, "Action");
        movie.setId(1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        // Act
        MovieResponse response = movieService.getMovieById(1L);

        // Assert
        assertEquals("Test Movie", response.getTitle());
    }

    @Test
    void testGetMovieById_NotFound() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(99L));
    }
}
