package com.movies.movieproject.service;

import com.movies.movieproject.dto.AddRatingRequest;
import com.movies.movieproject.dto.RatingResponse;
import com.movies.movieproject.exception.MovieNotFoundException;
import com.movies.movieproject.model.Movie;
import com.movies.movieproject.model.Rating;
import com.movies.movieproject.repository.MovieRepository;
import com.movies.movieproject.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RatingService Unit Tests")
class RatingServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingService ratingService;

    private Movie testMovie;
    private Rating testRating;
    private AddRatingRequest ratingRequest;

    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("The Matrix");
        testMovie.setDirector("Wachowski Brothers");
        testMovie.setReleaseYear(1999);

        testRating = new Rating();
        testRating.setId(1L);
        testRating.setMovie(testMovie);
        testRating.setUserName("Charlie");
        testRating.setStars(5);
        testRating.setComment("Mind-blowing!");
        testRating.setCreatedAt(LocalDateTime.now());

        ratingRequest = new AddRatingRequest();
        ratingRequest.setMovieId(1L);
        ratingRequest.setUserName("Charlie");
        ratingRequest.setStars(5);
        ratingRequest.setComment("Mind-blowing!");
    }

    @Test
    @DisplayName("Should add rating successfully")
    void testAddRating() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        RatingResponse result = ratingService.addRating(ratingRequest);

        assertNotNull(result);
        assertEquals("Charlie", result.getUserName());
        assertEquals(5, result.getStars());
        assertEquals("Mind-blowing!", result.getComment());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    @DisplayName("Should throw exception when adding rating to non-existent movie")
    void testAddRatingMovieNotFound() {
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        ratingRequest.setMovieId(999L);

        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(ratingRequest);
        });
        verify(movieRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    @DisplayName("Should get all ratings for a movie")
    void testGetRatingsByMovieId() {
        Rating rating2 = new Rating();
        rating2.setId(2L);
        rating2.setMovie(testMovie);
        rating2.setUserName("Diana");
        rating2.setStars(4);
        rating2.setComment("Great movie!");
        rating2.setCreatedAt(LocalDateTime.now());

        List<Rating> ratings = Arrays.asList(testRating, rating2);
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Charlie", result.get(0).getUserName());
        assertEquals("Diana", result.get(1).getUserName());
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("Should throw exception when getting ratings for non-existent movie")
    void testGetRatingsByMovieIdNotFound() {
        when(movieRepository.existsById(999L)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.getRatingsByMovieId(999L);
        });
        verify(movieRepository, times(1)).existsById(999L);
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }

    @Test
    @DisplayName("Should handle movie with no ratings")
    void testGetRatingsByMovieIdEmpty() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList());

        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }
}
