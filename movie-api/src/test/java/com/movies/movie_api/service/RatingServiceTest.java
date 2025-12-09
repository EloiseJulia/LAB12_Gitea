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
    void addRating_Success() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("User1");
        request.setStars(5);
        request.setComment("Great!");

        Movie movie = new Movie();
        movie.setId(1L);

        Rating savedRating = new Rating(movie, "User1", 5, "Great!");
        savedRating.setId(10L);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        RatingResponse response = ratingService.addRating(request);

        assertNotNull(response);
        assertEquals("User1", response.getUserName());
        assertEquals(5, response.getStars());
    }

    @Test
    void addRating_MovieNotFound() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(99L);

        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(request));
    }

    @Test
    void getRatingsByMovieId_Success() {
        Long movieId = 1L;
        Movie movie = new Movie();
        movie.setId(movieId);
        Rating rating = new Rating(movie, "User", 4, "Good");

        when(movieRepository.existsById(movieId)).thenReturn(true);
        when(ratingRepository.findByMovieId(movieId)).thenReturn(Collections.singletonList(rating));

        List<RatingResponse> results = ratingService.getRatingsByMovieId(movieId);

        assertFalse(results.isEmpty());
        assertEquals(1, results.size());
    }
}
