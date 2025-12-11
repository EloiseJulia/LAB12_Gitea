package com.movies.service;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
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
public class RatingServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieServiceImpl movieService; // addRating 在这个类里

    @Test
    void testAddRatingSuccess() {
        Movie movie = new Movie(1L, "Test", 2023, "Director");
        Rating rating = new Rating();
        rating.setScore(9);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating);

        Rating result = movieService.addRating(1L, rating);

        assertNotNull(result);
        assertEquals(9, result.getScore());
        assertEquals(movie, result.getMovie());
    }

    @Test
    void testAddRatingMovieNotFound() {
        Rating rating = new Rating();
        rating.setScore(5);

        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                movieService.addRating(99L, rating)
        );

        assertTrue(ex.getMessage().contains("Movie not found"));
    }
}
