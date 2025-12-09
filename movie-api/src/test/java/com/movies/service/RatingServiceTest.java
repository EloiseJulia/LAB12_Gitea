package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import com.movies.exception.MovieNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    MovieRepository movieRepository;

    @Mock
    RatingRepository ratingRepository;

    @InjectMocks
    RatingService ratingService;

    @Test
    void addRating_success_returnsResponse() {
        Movie m = new Movie("T","D",2020,"Drama");
        m.setId(1L);

        AddRatingRequest req = new AddRatingRequest(1L, "bob", 5, "nice");
        when(movieRepository.findById(1L)).thenReturn(Optional.of(m));

        Rating saved = new Rating();
        saved.setId(7L);
        saved.setMovie(m);
        saved.setUserName("bob");
        saved.setStars(5);
        saved.setComment("nice");
        saved.setCreatedAt(LocalDateTime.now());

        when(ratingRepository.save(org.mockito.ArgumentMatchers.any(Rating.class))).thenReturn(saved);

        RatingResponse resp = ratingService.addRating(req);
        assertThat(resp.getId()).isEqualTo(7L);
        assertThat(resp.getUserName()).isEqualTo("bob");
        assertThat(resp.getStars()).isEqualTo(5);
    }

    @Test
    void getRatingsByMovieId_notFound_throws() {
        when(movieRepository.existsById(99L)).thenReturn(false);
        assertThrows(MovieNotFoundException.class, () -> ratingService.getRatingsByMovieId(99L));
    }
}
