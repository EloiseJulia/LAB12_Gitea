package com.movies.movie_api.service;

import com.movies.movie_api.dto.request.AddRatingRequest;
import com.movies.movie_api.dto.response.RatingResponse;
import com.movies.movie_api.exception.InvalidRatingException;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void addRating_ShouldSuccess_WhenValid() {
        AddRatingRequest req = new AddRatingRequest();
        req.setMovieId(1L);
        req.setStars(5);
        req.setUserName("Alice");

        when(movieRepository.findById(1L))
                .thenReturn(Optional.of(new Movie()));

        // 让 ratingService.addRating() 中 save 不报 null
        when(ratingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RatingResponse response = ratingService.addRating(req);

        assertNotNull(response);
        assertEquals(5, response.getStars());
        verify(ratingRepository, times(1)).save(any());
    }

    @Test
    void addRating_ShouldThrow_WhenStarsInvalid() {
        AddRatingRequest req = new AddRatingRequest();
        req.setMovieId(1L);
        req.setStars(6);

        when(movieRepository.findById(1L))
                .thenReturn(Optional.of(new Movie()));

        assertThrows(InvalidRatingException.class,
                () -> ratingService.addRating(req));
    }

    @Test
    void addRating_ShouldThrow_WhenMovieNotFound() {
        AddRatingRequest req = new AddRatingRequest();
        req.setMovieId(99L);

        when(movieRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class,
                () -> ratingService.addRating(req));
    }
}
