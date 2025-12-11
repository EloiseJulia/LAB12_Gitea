package com.movies.service;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExceptionTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void testUpdateMovie_ThrowsExceptionWhenNotFound() {
        // Arrange
        Movie updatedMovie = new Movie("Updated", "Director", 2024, "Description");
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> movieService.updateMovie(99L, updatedMovie));
        
        assertEquals("Movie not found with id: 99", exception.getMessage());
        verify(movieRepository, times(1)).findById(99L);
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testDeleteMovie_ThrowsExceptionWhenNotFound() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> movieService.deleteMovie(99L));
        
        assertEquals("Movie not found with id: 99", exception.getMessage());
        verify(movieRepository, times(1)).findById(99L);
        verify(movieRepository, never()).delete(any());
    }

    @Test
    void testCreateMovie_ThrowsExceptionForInvalidData() {
        // Arrange
        Movie invalidMovie = new Movie(null, null, null, null);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.createMovie(invalidMovie));
        
        assertTrue(exception.getMessage().contains("Movie title is required"));
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testUpdateMovie_InvalidYear_ThrowsException() {
        // Arrange
        Movie invalidMovie = new Movie("Title", "Director", 1887, "Description");
        when(movieRepository.findById(1L)).thenReturn(Optional.of(new Movie("Title", "Director", 2020, "Description")));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.updateMovie(1L, invalidMovie));
        
        assertEquals("Release year must be between 1888 and 2100", exception.getMessage());
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testUpdateMovie_NullDirector_ThrowsException() {
        // Arrange
        Movie invalidMovie = new Movie("Title", null, 2023, "Description");
        when(movieRepository.findById(1L)).thenReturn(Optional.of(new Movie("Title", "Director", 2020, "Description")));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.updateMovie(1L, invalidMovie));
        
        assertEquals("Movie director is required", exception.getMessage());
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, never()).save(any());
    }

    @Test
    void testUpdateMovie_EmptyTitle_ThrowsException() {
        // Arrange
        Movie invalidMovie = new Movie("", "Director", 2023, "Description");
        when(movieRepository.findById(1L)).thenReturn(Optional.of(new Movie("Title", "Director", 2020, "Description")));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> movieService.updateMovie(1L, invalidMovie));
        
        assertEquals("Movie title is required", exception.getMessage());
        verify(movieRepository, times(1)).findById(1L);
        verify(movieRepository, never()).save(any());
    }
}
