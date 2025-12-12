package com.movies.movie_api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.movies.movie_api.dto.AddRatingRequest;
import com.movies.movie_api.dto.RatingResponse;
import com.movies.movie_api.exception.InvalidRatingException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;

@ExtendWith(MockitoExtension.class)
public class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    public void addRating_WithValidData_ShouldSaveRating() {

        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("testuser");
        request.setStars(4);
        request.setComment("Great movie!");

        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        Rating savedRating = new Rating(movie, "testuser", 4, "Great movie!");
        savedRating.setId(1L);
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        RatingResponse result = ratingService.addRating(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("testuser", result.getUserName());
        assertEquals(4, result.getStars());
        assertEquals("Great movie!", result.getComment());
        assertEquals(1L, result.getMovieId());
    }

    @Test
    public void addRating_WithInvalidStars_ShouldThrowException() {

        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("testuser");
        request.setStars(6);

        assertThrows(InvalidRatingException.class, () -> {
            ratingService.addRating(request);
        });

        verify(movieRepository, never()).findById(any());
        verify(ratingRepository, never()).save(any());
    }

    @Test
    public void getRatingsByMovieId_WithValidMovieId_ShouldReturnRatings() {

        Long movieId = 1L;
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie.setId(movieId);

        Rating rating1 = new Rating(movie, "user1", 5, "Excellent!");
        Rating rating2 = new Rating(movie, "user2", 4, "Very good");
        when(movieRepository.existsById(movieId)).thenReturn(true);
        when(ratingRepository.findByMovieId(movieId)).thenReturn(Arrays.asList(rating1, rating2));

        List<RatingResponse> result = ratingService.getRatingsByMovieId(movieId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("user1", result.get(0).getUserName());
        assertEquals("user2", result.get(1).getUserName());
    }
}