package com.student.movies.service;

import com.student.movies.dto.AddRatingRequest;
import com.student.movies.model.Movie;
import com.student.movies.model.Rating;
import com.student.movies.repository.MovieRepository;
import com.student.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RatingServiceTest {

    @Test
    void addRating_movieNotFound_throws() {
        MovieRepository movieRepo = mock(MovieRepository.class);
        RatingRepository ratingRepo = mock(RatingRepository.class);
        when(movieRepo.findById(1L)).thenReturn(Optional.empty());

        RatingService svc = new RatingService(ratingRepo, movieRepo);
        AddRatingRequest req = new AddRatingRequest();
        req.setMovieId(1L);
        req.setUserName("John");
        req.setStars(5);

        assertThrows(RuntimeException.class, () -> svc.addRating(req));
    }

    @Test
    void getRatingsByMovieId_movieNotFound_throws() {
        MovieRepository movieRepo = mock(MovieRepository.class);
        RatingRepository ratingRepo = mock(RatingRepository.class);
        when(movieRepo.existsById(2L)).thenReturn(false);

        RatingService svc = new RatingService(ratingRepo, movieRepo);
        assertThrows(RuntimeException.class, () -> svc.getRatingsByMovieId(2L));
    }

    @Test
    void addRating_success() {
        MovieRepository movieRepo = mock(MovieRepository.class);
        RatingRepository ratingRepo = mock(RatingRepository.class);
        Movie m = new Movie("T", "D", 2000, "G");
        m.setId(1L);
        when(movieRepo.findById(1L)).thenReturn(Optional.of(m));
        when(ratingRepo.save(any(Rating.class))).thenAnswer(inv -> {
            Rating r = inv.getArgument(0);
            r.setId(123L);
            return r;
        });

        RatingService svc = new RatingService(ratingRepo, movieRepo);
        AddRatingRequest req = new AddRatingRequest();
        req.setMovieId(1L);
        req.setUserName("John");
        req.setStars(4);
        var res = svc.addRating(req);

        assertEquals("John", res.getUserName());
        assertEquals(4, res.getStars());
        assertEquals(123L, res.getId());
    }
}
