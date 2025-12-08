package com.movies.movie_api.service;

import com.movies.movie_api.dto.MovieResponse;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void testGetMovieById_Success() {
        Movie mockMovie = new Movie();
        mockMovie.setId(1L);
        mockMovie.setTitle("Inception");
        when(movieRepository.findById(1L)).thenReturn(Optional.of(mockMovie));

        MovieResponse result = movieService.getMovieById(1L);

        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
    }
}