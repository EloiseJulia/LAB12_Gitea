package com.movies.movie_api.service;

import com.movies.movie_api.dto.AddRatingRequest;
import com.movies.movie_api.dto.RatingResponse;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void testAddRating() {
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi", null);
        movie.setId(1L);
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("Test User");
        request.setStars(5);
        request.setComment("Great movie!");

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenAnswer(i -> i.getArguments()[0]);

        RatingResponse result = ratingService.addRating(request);

        assertNotNull(result);
        assertEquals("Test User", result.getUserName());
        assertEquals(5, result.getStars());
    }

    @Test
    void testAddRating_movieNotFound() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(99L);
        request.setUserName("Test User");
        request.setStars(5);

        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(request);
        });
    }

    @Test
    void testGetRatingsByMovieId() {
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi", null);
        movie.setId(1L);
        Rating rating = new Rating(movie, "Test User", 5, "comment");

        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of(rating));

        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals("Test User", result.get(0).getUserName());
    }

    @Test
    void testGetRatingsByMovieId_movieNotFound() {
        when(movieRepository.existsById(99L)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.getRatingsByMovieId(99L);
        });
    }
}
