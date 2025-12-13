package com.movies.movie_api.service;

import com.movies.movie_api.entity.Rating;
import com.movies.movie_api.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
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
        Rating rating = new Rating(1L, 5, "Great movie!");
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating);

        Rating savedRating = ratingService.addRating(rating);
        assertEquals(5, savedRating.getStars());
    }

    @Test
    void shouldGetRatingsByMovieId() {
        Rating rating1 = new Rating(1L, 4, "Good");
        Rating rating2 = new Rating(1L, 5, "Excellent");
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));

        List<Rating> ratings = ratingService.getRatingsByMovieId(1L);
        assertEquals(2, ratings.size());
    }
}
