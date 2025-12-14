package com.movies.service;

import com.movies.Movie;
import com.movies.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingsServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingsService ratingsService;

    @Test
    void testUpdateRatingValid() {
        Movie movie = new Movie();
        movie.setId(1L);
        movie.setRating(5.0);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);

        Movie updated = ratingsService.updateRating(1L, 9.0);
        assertEquals(9.0, updated.getRating());
    }

    @Test
    void testUpdateRatingInvalid() {
        assertThrows(IllegalArgumentException.class, () -> {
            ratingsService.updateRating(1L, 11.0);
        });
    }

    @Test
    void testUpdateRatingMovieNotFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> {
            ratingsService.updateRating(99L, 5.0);
        });
    }
}