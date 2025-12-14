package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.InvalidRatingException;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Optional;

class RatingServiceTest {
    private RatingRepository ratingRepository;
    private MovieRepository movieRepository;
    private RatingService ratingService;

    @BeforeEach
    void setup() {
        ratingRepository = Mockito.mock(RatingRepository.class);
        movieRepository = Mockito.mock(MovieRepository.class);
        ratingService = new RatingService(ratingRepository, movieRepository);
    }

    @Test
    void addRating_movieNotFound_throws() {
        AddRatingRequest req = new AddRatingRequest();
        req.setMovieId(1L);
        req.setUserName("u");
        req.setStars(5);
        Mockito.when(movieRepository.findById(1L)).thenReturn(Optional.empty());
        Assertions.assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(req));
    }

    @Test
    void addRating_invalidStars_throws() {
        Movie m = new Movie("T","D",2000,"G");
        Mockito.when(movieRepository.findById(1L)).thenReturn(Optional.of(m));
        AddRatingRequest req = new AddRatingRequest();
        req.setMovieId(1L);
        req.setUserName("u");
        req.setStars(0);
        Assertions.assertThrows(InvalidRatingException.class, () -> ratingService.addRating(req));
    }

    @Test
    void getRatingsByMovieId_returnsList() {
        Movie m = new Movie("T","D",2000,"G");
        m.setId(1L);
        Mockito.when(movieRepository.findById(1L)).thenReturn(Optional.of(m));
        Mockito.when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.singletonList(new Rating(m, "u", 5, "c")));
        Assertions.assertEquals(1, ratingService.getRatingsByMovieId(1L).size());
    }
}
