package com.movies.movie_api.service;

import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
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
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie testMovie;

    @BeforeEach
    void setUp() {
        testMovie = new Movie(1L, "Inception", "Christopher Nolan", 2010);
    }

    @Test
    void shouldReturnAllMovies() {
        when(movieRepository.findAll()).thenReturn(Arrays.asList(testMovie));
        List<Movie> movies = movieService.getAllMovies();
        assertEquals(1, movies.size());
    }

    @Test
    void shouldSaveMovie() {
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);
        Movie savedMovie = movieService.addMovie(testMovie);
        assertNotNull(savedMovie);
        assertEquals("Inception", savedMovie.getTitle());
    }

    @Test
    void shouldGetMovieById() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        Movie foundMovie = movieService.getMovieById(1L);
        assertEquals(1L, foundMovie.getId());
    }
}
