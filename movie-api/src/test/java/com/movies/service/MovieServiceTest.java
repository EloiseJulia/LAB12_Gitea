package com.movies.service;

import com.movies.entity.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {
    
    @Mock
    private MovieRepository movieRepository;
    
    @InjectMocks
    private MovieServiceImpl movieService;
    
    @Test
    public void testAddMovie() {
        Movie movie = new Movie("Test Movie", 2023, "Test Director");
        
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);
        
        Movie result = movieService.addMovie(movie);
        
        assertNotNull(result);
        assertEquals("Test Movie", result.getTitle());
    }
}
