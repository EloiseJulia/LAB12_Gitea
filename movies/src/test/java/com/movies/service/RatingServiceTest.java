package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.InvalidRatingException;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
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
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void addRating_success_returnsResponse() {
        Movie movie = new Movie("Title", "Dir", 2020, "G");
        movie.setId(1L);

        AddRatingRequest req = new AddRatingRequest(1L, "bob", 5, "Great");

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        Rating saved = new Rating(movie, "bob", 5, "Great");
        saved.setId(100L);
        when(ratingRepository.save(any(Rating.class))).thenReturn(saved);

        RatingResponse resp = ratingService.addRating(req);

        assertNotNull(resp);
        assertEquals(100L, resp.getId());
        assertEquals("bob", resp.getUserName());
        assertEquals(5, resp.getStars());
        assertEquals("Great", resp.getComment());
    }

    @Test
    void addRating_1star_withoutComment_throwsInvalidRatingException() {
        AddRatingRequest req = new AddRatingRequest(1L, "sam", 1, null);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(new Movie()));

        assertThrows(InvalidRatingException.class, () -> ratingService.addRating(req));
    }

    @Test
    void getRatingsByMovieId_movieNotFound_throws() {
        when(movieRepository.existsById(99L)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> ratingService.getRatingsByMovieId(99L));
    }
}
