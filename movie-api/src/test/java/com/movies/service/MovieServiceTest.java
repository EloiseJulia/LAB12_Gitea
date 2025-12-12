package com.movies.service;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository repository;

    @InjectMocks
    private MovieService service;

    @Test
    void testCreateMovie_Success() {
        Movie movie = new Movie("Inception", "Nolan", 2010, 9.0);
        when(repository.save(any(Movie.class))).thenReturn(movie);
        
        Movie created = service.createMovie(movie);
        assertNotNull(created);
        assertEquals("Inception", created.getTitle());
    }

    @Test
    void testCreateMovie_InvalidRating() {
        Movie movie = new Movie("Bad Movie", "Unknown", 2020, 11.0); // Rating 11 is invalid
        assertThrows(IllegalArgumentException.class, () -> {
            service.createMovie(movie);
        });
    }
}
