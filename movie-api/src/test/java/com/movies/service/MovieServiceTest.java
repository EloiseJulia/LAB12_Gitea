package com.movies.service;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository repository;

    @InjectMocks
    private MovieService service;

    @Test
    void shouldReturnAllMovies() {
        when(repository.findAll()).thenReturn(List.of(new Movie("Inception", "Nolan", 2010)));
        List<Movie> movies = service.getAllMovies();
        assertEquals(1, movies.size());
        assertEquals("Inception", movies.get(0).getTitle());
    }

    @Test
    void shouldAddMovie() {
        Movie movie = new Movie("Dune", "Villeneuve", 2021);
        when(repository.save(any(Movie.class))).thenReturn(movie);
        Movie saved = service.addMovie(movie);
        assertNotNull(saved);
        assertEquals("Dune", saved.getTitle());
    }
}
