package com.movies.service;

import com.movies.dto.MovieDTO;
import com.movies.entity.Movie;
import com.movies.exception.MovieNotFoundException;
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
class MovieServiceTest {
    
    @Mock private MovieRepository movieRepository;
    @InjectMocks private MovieService movieService;
    
    @Test
    void getMovieById_ExistingId_ReturnsMovie() {
        Long movieId = 1L;
        Movie movie = Movie.builder()
                .id(movieId)
                .title("Test Movie")
                .director("Test Director")
                .releaseYear(2023)
                .build();
        
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        
        MovieDTO result = movieService.getMovieById(movieId);
        
        assertEquals(movieId, result.getId());
        assertEquals("Test Movie", result.getTitle());
        verify(movieRepository).findById(movieId);
    }
    
    @Test
    void getMovieById_NonExistingId_ThrowsException() {
        Long invalidId = 999L;
        when(movieRepository.findById(invalidId)).thenReturn(Optional.empty());
        
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(invalidId));
    }
    
    @Test
    void deleteMovie_ExistingId_DeletesSuccessfully() {
        Long movieId = 1L;
        when(movieRepository.existsById(movieId)).thenReturn(true);
        
        movieService.deleteMovie(movieId);
        
        verify(movieRepository).deleteById(movieId);
    }
    
    @Test
    void deleteMovie_NonExistingId_ThrowsException() {
        Long invalidId = 999L;
        when(movieRepository.existsById(invalidId)).thenReturn(false);
        
        assertThrows(MovieNotFoundException.class, () -> movieService.deleteMovie(invalidId));
        verify(movieRepository, never()).deleteById(invalidId);
    }
}