package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void getAllMovies_ShouldReturnMovieList() {
        // Arrange
        Movie m1 = new Movie("Movie 1", "Dir 1", 2020, "Action");
        Movie m2 = new Movie("Movie 2", "Dir 2", 2021, "Drama");
        when(movieRepository.findAll()).thenReturn(Arrays.asList(m1, m2));

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Movie 1", result.get(0).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    void getMovieById_ShouldReturnMovie() {
        // Arrange
        Movie movie = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        // Act
        MovieResponse response = movieService.getMovieById(1L);

        // Assert
        assertNotNull(response);
        assertEquals("Inception", response.getTitle());
    }
}