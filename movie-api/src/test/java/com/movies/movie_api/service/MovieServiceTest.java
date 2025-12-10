package com.movies.movie_api.service;

import com.movies.movie_api.dto.MovieResponse;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void testGetMovieById_Success() {
        Movie movie = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        MovieResponse result = movieService.getMovieById(1L);
        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
    }

    @Test
    void testGetMovieById_NotFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(99L));
    }

    @Test
    void testGetAllMovies() {
        Movie m1 = new Movie("Test1", "Dir1", 2020, "Genre1");
        Movie m2 = new Movie("Test2", "Dir2", 2021, "Genre2");
        when(movieRepository.findAll()).thenReturn(Arrays.asList(m1, m2));

        List<MovieResponse> result = movieService.getAllMovies();

        assertEquals(2, result.size());
        assertEquals("Test1", result.get(0).getTitle());
    }
}
