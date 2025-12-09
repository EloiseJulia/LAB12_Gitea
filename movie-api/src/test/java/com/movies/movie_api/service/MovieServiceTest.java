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
import static org.mockito.ArgumentMatchers.any;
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

    @Test
    void testAddMovie_Success() {
        Movie inputMovie = new Movie();
        inputMovie.setTitle("Interstellar");

        Movie savedMovie = new Movie();
        savedMovie.setId(2L);
        savedMovie.setTitle("Interstellar");

        when(movieRepository.save(any(Movie.class))).thenReturn(savedMovie);

        MovieResponse result = movieService.addMovie(inputMovie);

        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Interstellar", result.getTitle());
    }

    @Test
    void testGetAllMovies_Success() {
        Movie m1 = new Movie(); m1.setTitle("M1");
        Movie m2 = new Movie(); m2.setTitle("M2");
        
        when(movieRepository.findAll()).thenReturn(Arrays.asList(m1, m2));

        List<MovieResponse> result = movieService.getAllMovies();

        assertEquals(2, result.size());
    }

    @Test
    void testGetMovieById_NotFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(99L);
        });
    }

    @Test
    void testGetAverageRating_NotFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getAverageRating(99L);
        });
    }
}