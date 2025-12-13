package com.movie.movie_project.service;

import com.movie.movie_project.dto.AddRatingRequest;
import com.movie.movie_project.dto.RatingResponse;
import com.movie.movie_project.exception.InvalidRatingException;
import com.movie.movie_project.model.Movie;
import com.movie.movie_project.model.Rating;
import com.movie.movie_project.repository.MovieRepository;
import com.movie.movie_project.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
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
public class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    private Movie movie;

    @BeforeEach
    void setup() {
        movie = new Movie("Test Movie", "Director", 2020, "Drama");
        movie.setId(1L);
    }

    @Test
    void addRating_success_returnsCreatedResponse() {
        AddRatingRequest req = new AddRatingRequest();
        req.setMovieId(1L);
        req.setUserName("Tester");
        req.setStars(4);
        req.setComment("Nice");

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        Rating saved = new Rating(movie, "Tester", 4, "Nice", LocalDateTime.now());
        saved.setId(10L);
        org.mockito.Mockito.doReturn(saved)
            .when(ratingRepository)
            .save(org.mockito.ArgumentMatchers.any(Rating.class));

        RatingResponse resp = ratingService.addRating(req);

        assertThat(resp).isNotNull();
        assertThat(resp.getId()).isEqualTo(10L);
        assertThat(resp.getStars()).isEqualTo(4);
    }

    @Test
    void addRating_invalidStars_throwsInvalidRatingException() {
        AddRatingRequest req = new AddRatingRequest();
        req.setMovieId(1L);
        req.setUserName("Tester");
        req.setStars(6); // invalid

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        assertThrows(InvalidRatingException.class, () -> ratingService.addRating(req));
    }

    @Test
    void getRatingsByMovieId_returnsList() {
        Rating r1 = new Rating(movie, "A", 3, "ok", LocalDateTime.now());
        r1.setId(1L);
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of(r1));

        var list = ratingService.getRatingsByMovieId(1L);
        assertThat(list).isNotNull();
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getStars()).isEqualTo(3);
    }
}
