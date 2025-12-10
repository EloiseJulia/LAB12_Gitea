package com.movies.service;

import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingService ratingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void addRating_valid_saves() {
        Movie movie = new Movie("Test", 2020);
        Rating rating = new Rating(8, "Good");
        when(ratingRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Rating saved = ratingService.addRating(movie, rating);

        assertNotNull(saved);
        assertEquals(8, saved.getScore());
        verify(ratingRepository, times(1)).save(rating);
    }

    @Test
    void addRating_invalidScore_throws() {
        Movie movie = new Movie("Test", 2020);
        Rating rating = new Rating(-1, "Bad");

        assertThrows(IllegalArgumentException.class, () -> ratingService.addRating(movie, rating));
    }

    @Test
    void findByMovieId_callsRepository() {
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of(new Rating(5, "Ok")));

        var list = ratingService.findByMovieId(1L);

        assertFalse(list.isEmpty());
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }
}
