package com.movies.service;

import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceExceptionTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void movieNotFound() {
        Long nonExistentId = 999L;
        when(movieRepository.findById(nonExistentId)).thenReturn(Optional.empty());

    
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieDTOById(nonExistentId);
        });
    }
}