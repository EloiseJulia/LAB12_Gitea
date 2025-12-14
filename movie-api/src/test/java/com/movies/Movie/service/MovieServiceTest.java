package com.movies.Movie.service;

import com.movies.Movie.model.Movie;
import com.movies.Movie.repository.MovieRepository;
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
    private MovieRepository repository;

    @InjectMocks
    private MovieService service;

    @Test
    void createMovie_ShouldSave_WhenValid() {
        Movie movie = new Movie(null, "Inception", "Nolan", 2010, 9.0);
        when(repository.save(any(Movie.class))).thenReturn(movie);
        
        Movie created = service.createMovie(movie);
        assertNotNull(created);
        assertEquals("Inception", created.getTitle());
    }

    @Test
    void createMovie_ShouldThrowException_WhenYearIsTooOld() {
        Movie movie = new Movie(null, "Old Movie", "Unknown", 1800, 5.0);
        
        assertThrows(IllegalArgumentException.class, () -> {
            service.createMovie(movie);
        });
    }

    @Test
    void createMovie_ShouldThrowException_WhenRatingIsInvalid() {
        Movie movie = new Movie(null, "Bad Rating", "Unknown", 2020, 11.0);
        
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            service.createMovie(movie);
        });
        assertEquals("Rating must be between 0 and 10", exception.getMessage());
    }
}