package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    private Movie testMovie;
    private Rating testRating;

    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Test Movie");

        testRating = new Rating();
        testRating.setId(1L);
        testRating.setMovie(testMovie);
        testRating.setStars(5);
        testRating.setUserName("User1");
        testRating.setComment("Great!");
        testRating.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void addRating_ShouldSaveAndReturnRating() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setStars(5);
        request.setUserName("User1");
        request.setComment("Great!");

        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        RatingResponse response = ratingService.addRating(request);

        assertNotNull(response);
        assertEquals(5, response.getStars());
        assertEquals("User1", response.getUserName());
    }

    @Test
    void addRating_ShouldThrowException_WhenMovieNotFound() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(99L);

        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(request));
    }

    @Test
    void getRatingsByMovieId_ShouldReturnListOfRatings() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(testRating));

        List<RatingResponse> ratings = ratingService.getRatingsByMovieId(1L);

        assertNotNull(ratings);
        assertEquals(1, ratings.size());
        assertEquals(5, ratings.get(0).getStars());
    }
}

