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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository repository;

    @InjectMocks
    private MovieService service;

    @Test
    void createMovie_ShouldReturnMovie_WhenValid() {
        Movie movie = new Movie(null, "Inception", "Nolan", 2010, "Sci-Fi");
        when(repository.save(any(Movie.class))).thenReturn(movie);
        Movie created = service.createMovie(movie);
        assertNotNull(created);
        assertEquals("Inception", created.getTitle());
    }

    @Test
    void createMovie_ShouldThrowException_WhenTitleEmpty() {
        Movie movie = new Movie(null, "", "Nolan", 2010, "Sci-Fi");
        assertThrows(IllegalArgumentException.class, () -> service.createMovie(movie));
    }

    @Test
    void getMovieById_ShouldReturnMovie_WhenExists() {
        Movie movie = new Movie(1L, "Inception", "Nolan", 2010, "Sci-Fi");
        when(repository.findById(1L)).thenReturn(Optional.of(movie));
        Movie found = service.getMovieById(1L);
        assertEquals(1L, found.getId());
    }
}
