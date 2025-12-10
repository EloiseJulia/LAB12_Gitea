package com.movies.movies_api.service;

import com.movies.movies_api.dto.AddRatingRequest;
import com.movies.movies_api.dto.RatingResponse;
import com.movies.movies_api.exception.MovieNotFoundException;
import com.movies.movies_api.model.Movie;
import com.movies.movies_api.model.Rating;
import com.movies.movies_api.repository.MovieRepository;
import com.movies.movies_api.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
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
    void shouldAddRatingSuccessfully() {
        Long movieId = 1L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        request.setUserName("John");
        request.setStars(5);

        Movie movie = new Movie();
        movie.setId(movieId);

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        Rating savedRating = new Rating(movie, "John", 5, null, LocalDateTime.now());
        savedRating.setId(100L);
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        RatingResponse response = ratingService.addRating(request);

        assertNotNull(response);
        assertEquals("John", response.getUserName());
        assertEquals(5, response.getStars());

        verify(ratingRepository).save(any(Rating.class));
    }

    @Test
    void shouldThrowException_WhenAddingRatingToUnknownMovie() {
        Long movieId = 999L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);

        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(request);
        });
    }

    @Test
    void shouldGetRatingsByMovieId() {
        Long movieId = 1L;
        when(movieRepository.existsById(movieId)).thenReturn(true);
        
        Rating rating = new Rating(new Movie(), "User", 4, "Good", null);
        when(ratingRepository.findByMovieId(movieId)).thenReturn(Collections.singletonList(rating));

        List<RatingResponse> results = ratingService.getRatingsByMovieId(movieId);

        assertEquals(1, results.size());
        assertEquals(4, results.get(0).getStars());
    }
}