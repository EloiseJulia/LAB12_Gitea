package com.movies.service;

import com.movies.Movie;
import com.movies.MovieRepository;
import com.movies.MovieService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest
class MovieServiceTest {

    @Autowired
    private MovieService movieService;

    @MockBean
    private MovieRepository repository;

    @Test
    void testAddValidMovie() {

        Movie movie = new Movie();
        movie.setTitle("Interstellar");
        movie.setDirector("Christopher Nolan");
        

        when(repository.save(movie)).thenReturn(movie);


        Movie savedMovie = movieService.addMovie(movie);


        assertNotNull(savedMovie);
        assertEquals("Interstellar", savedMovie.getTitle());
    }

    @Test
    void testAddInvalidMovie() {
        Movie badMovie = new Movie();
        badMovie.setDirector("Nobody");

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            movieService.addMovie(badMovie);
        });

        assertEquals("Movie title cannot be empty", exception.getMessage());
    }

    @Test
    void testGetAllMovies() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<Movie> movies = movieService.getAllMovies();
        assertNotNull(movies);
        assertTrue(movies.isEmpty());
    }
}