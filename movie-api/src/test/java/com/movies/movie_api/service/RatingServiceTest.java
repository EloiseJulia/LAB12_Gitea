package com.movies.movie_api.service;

import com.movies.movie_api.entity.Rating;
import com.movies.movie_api.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void shouldAddRating() {
        Rating rating = new Rating(1L, 5, "Great!");
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating);
        Rating saved = ratingService.addRating(rating);
        assertEquals(5, saved.getStars());
    }

    @Test
    void shouldGetRatingsByMovieId() {
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(new Rating(), new Rating()));
        List<Rating> ratings = ratingService.getRatingsByMovieId(1L);
        assertEquals(2, ratings.size());
    }

    @Test
    void shouldReturnEmptyListWhenNoRatings() {
        when(ratingRepository.findByMovieId(99L)).thenReturn(Collections.emptyList());
        List<Rating> ratings = ratingService.getRatingsByMovieId(99L);
        assertTrue(ratings.isEmpty());
    }
}
