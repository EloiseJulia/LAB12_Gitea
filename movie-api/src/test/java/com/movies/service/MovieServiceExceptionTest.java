package com.movies.service;

import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MovieServiceExceptionTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void updateMovie_NonExistingId_ShouldThrowException() {
        // Arrange
        Long nonExistingId = 99L;
        Movie movieDetails = new Movie();
        movieDetails.setTitle("Updated Movie");
        movieDetails.setReleaseYear(2024);
        when(movieRepository.findById(nonExistingId)).thenReturn(java.util.Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> movieService.updateMovie(nonExistingId, movieDetails));
    }

    @Test
    void deleteMovie_NonExistingId_ShouldThrowException() {
        // Arrange
        Long nonExistingId = 99L;
        when(movieRepository.findById(nonExistingId)).thenReturn(java.util.Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> movieService.deleteMovie(nonExistingId));
    }
}