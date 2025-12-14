package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    @DisplayName("Should return movie response when movie exists")
    void getMovieById_ShouldReturnMovie_WhenFound() {
        // Arrange
        Long movieId = 1L;
        Movie movie = new Movie();
        movie.setId(movieId);
        movie.setTitle("Inception");
        // Ensure ratings list is initialized to avoid NullPointerException in converter
        movie.setRatings(new ArrayList<>());

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        // Act
        MovieResponse response = movieService.getMovieById(movieId);

        // Assert
        assertNotNull(response);
        assertEquals(movieId, response.getId());
        assertEquals("Inception", response.getTitle());
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when movie does not exist")
    void getMovieById_ShouldThrowException_WhenNotFound() {
        // Arrange
        Long movieId = 99L;
        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(movieId));
    }
}