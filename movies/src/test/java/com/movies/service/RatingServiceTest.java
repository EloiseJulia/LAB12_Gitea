package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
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
import java.util.List;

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
    void addRating_1star_withoutComment_succeeds() {
        Movie movie = new Movie("Title", "Dir", 2020, "G");
        movie.setId(1L);

        AddRatingRequest req = new AddRatingRequest(1L, "sam", 1, null);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        Rating saved = new Rating(movie, "sam", 1, null);
        saved.setId(200L);
        when(ratingRepository.save(any(Rating.class))).thenReturn(saved);

        RatingResponse resp = ratingService.addRating(req);

        assertNotNull(resp);
        assertEquals(200L, resp.getId());
        assertEquals(1, resp.getStars());
        assertNull(resp.getComment());
    }

    @Test
    void getRatingsByMovieId_movieNotFound_throws() {
        when(movieRepository.existsById(99L)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> ratingService.getRatingsByMovieId(99L));
    }

    @Test
    void addRating_movieNotFound_throwsMovieNotFoundException() {
        AddRatingRequest req = new AddRatingRequest(2L, "joe", 4, "ok");
        when(movieRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(req));
    }

    @Test
    void getRatingsByMovieId_returnsResponses() {
        Movie movie = new Movie("M", "D", 1999, "G");
        movie.setId(3L);

        Rating r1 = new Rating(movie, "a", 2, "c");
        Rating r2 = new Rating(movie, "b", 5, "d");

        when(movieRepository.existsById(3L)).thenReturn(true);
        when(ratingRepository.findByMovieId(3L)).thenReturn(List.of(r1, r2));

        var list = ratingService.getRatingsByMovieId(3L);

        assertNotNull(list);
        assertEquals(2, list.size());
        assertEquals(2, list.get(0).getStars());
    }
}
