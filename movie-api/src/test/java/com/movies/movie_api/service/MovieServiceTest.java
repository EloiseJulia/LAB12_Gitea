package com.movies.movie_api.service;

import com.movies.movie_api.dto.MovieResponse;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void testGetAllMovies() {
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi", null);
        movie.setId(1L); // Set an ID
        when(movieRepository.findAll()).thenReturn(List.of(movie));
        when(movieRepository.existsById(1L)).thenReturn(true); // Mock existsById
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());

        List<MovieResponse> result = movieService.getAllMovies();

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals("Inception", result.get(0).getTitle());
    }

    @Test
    void testGetMovieById_found() {
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi", null);
        movie.setId(1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(movieRepository.existsById(1L)).thenReturn(true); // Mock existsById
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());

        MovieResponse result = movieService.getMovieById(1L);

        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
    }

    @Test
    void testGetMovieById_notFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(99L);
        });
    }
}
