package com.movies.service;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieServiceImpl movieService;  // Ensure it's the actual service to be tested

    private Rating rating;

    @BeforeEach
    void setUp() {
        rating = new Rating();
    }

    // Test: Should reject negative rating
    @Test
    void shouldRejectNegativeRating() {
        // given
        rating.setScore(-1);

        // when + then
        assertThrows(RuntimeException.class, () ->
                movieService.addRating(1L, rating)
        );

        // Verify: invalid rating is not saved
        verify(ratingRepository, never()).save(rating);
    }

    // Test: Should reject zero rating
    @Test
    void shouldRejectZeroRating() {
        // given
        rating.setScore(0);

        // when + then
        assertThrows(RuntimeException.class, () ->
                movieService.addRating(1L, rating)
        );

        // Verify: invalid rating is not saved
        verify(ratingRepository, never()).save(rating);
    }

    // Test: Should accept valid positive rating
    @Test
    void shouldAcceptPositiveRating() {
        // given
        rating.setScore(5);  // valid rating

        // when
        when(movieRepository.findById(1L)).thenReturn(java.util.Optional.of(new Movie()));
        when(ratingRepository.save(rating)).thenReturn(rating);

        Rating savedRating = movieService.addRating(1L, rating);

        // then
        assertNotNull(savedRating);
        assertEquals(5, savedRating.getScore());  // valid positive rating

        // Verify: rating is saved
        verify(ratingRepository, times(1)).save(rating);
    }

    // Test: Movie not found exception
    @Test
    void shouldThrowExceptionIfMovieNotFound() {
        // given
        when(movieRepository.findById(1L)).thenReturn(java.util.Optional.empty());

        // when + then
        assertThrows(RuntimeException.class, () ->
                movieService.addRating(1L, rating)
        );

        // Verify: save is never called if movie is not found
        verify(ratingRepository, never()).save(rating);
    }
}
