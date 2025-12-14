package com.movies.movie_api.service;

import com.movies.movie_api.entity.Movie;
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
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void shouldAddMovie() {
        Movie movie = new Movie("Inception", "Sci-Fi", 2010);
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);
        Movie saved = movieService.addMovie(movie);
        assertNotNull(saved);
        assertEquals("Inception", saved.getTitle());
    }

    @Test
    void shouldGetAllMovies() {
        when(movieRepository.findAll()).thenReturn(Arrays.asList(new Movie(), new Movie()));
        List<Movie> movies = movieService.getAllMovies();
        assertEquals(2, movies.size());
    }

    @Test
    void shouldGetMovieById_Found() {
        Movie movie = new Movie("Avatar", "Sci-Fi", 2009);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        Movie found = movieService.getMovieById(1L);
        assertNotNull(found);
    }

    @Test
    void shouldGetMovieById_NotFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());
        Movie found = movieService.getMovieById(99L);
        assertNull(found, "Should return null when movie not found");
    }
}
