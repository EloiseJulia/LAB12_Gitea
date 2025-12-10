package com.movies.movie.service;

import com.movies.movie.dto.AddRatingRequest;
import com.movies.movie.dto.RatingResponse;
import com.movies.movie.exception.MovieNotFoundException;
import com.movies.movie.model.Movie;
import com.movies.movie.model.Rating;
import com.movies.movie.repository.MovieRepository;
import com.movies.movie.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void addRating_savesAndReturnsResponse() {
        Movie movie = new Movie("Interstellar", "Christopher Nolan", 2014, "Sci-Fi");
        movie.setId(2L);
        AddRatingRequest request = new AddRatingRequest(2L, "tom", 4, "good");

        when(movieRepository.findById(2L)).thenReturn(Optional.of(movie));

        Rating saved = new Rating(movie, "tom", 4, "good", LocalDateTime.now());
        saved.setId(10L);
        when(ratingRepository.save(any())).thenReturn(saved);

        RatingResponse response = ratingService.addRating(request);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals(4, response.getStars());
    }

    @Test
    void getRatingsByMovieId_movieNotExists_throws() {
        when(movieRepository.existsById(50L)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> ratingService.getRatingsByMovieId(50L));
    }

    @Test
    void convertToResponse_mapsCorrectly() {
        Movie movie = new Movie("Interstellar", "Christopher Nolan", 2014, "Sci-Fi");
        Rating rating = new Rating(movie, "tom", 5, "ok", LocalDateTime.now());
        rating.setId(7L);

        RatingResponse response = ratingService.convertToResponse(rating);

        assertEquals(7L, response.getId());
        assertEquals(5, response.getStars());
        assertEquals("tom", response.getUserName());
    }
}

