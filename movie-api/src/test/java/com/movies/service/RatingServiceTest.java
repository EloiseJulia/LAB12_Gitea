package com.movies.service;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.exception.InvalidRatingException;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieService movieService;

    @InjectMocks
    private RatingService ratingService;

    private Movie movie;

    @BeforeEach
    void setUp() {
        movie = new Movie("Test Movie", "Director", 2020, "Drama");
        movie.setId(1L);
    }

    @Test
    void createRating_withValidData_shouldSaveAndReturnRating() {
        Rating r = new Rating();
        r.setScore(5);
        r.setReviewerName("tester");
        r.setComment("great");

        when(movieService.getMovieById(1L)).thenReturn(movie);
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> {
            Rating saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        Rating created = ratingService.createRating(1L, r);

        assertNotNull(created);
        assertEquals(1L, created.getId());
        assertEquals(5, created.getScore());
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void createRating_withInvalidScore_shouldThrowInvalidRatingException() {
        Rating r = new Rating();
        r.setScore(0); // invalid
        r.setReviewerName("tester");

        InvalidRatingException ex = assertThrows(InvalidRatingException.class, () -> ratingService.createRating(1L, r));
        assertTrue(ex.getMessage().toLowerCase().contains("between 1 and 5") || ex.getMessage().toLowerCase().contains("score"));
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void getAverageRatingForMovie_shouldReturnCorrectAverage() {
        Rating r1 = new Rating(); r1.setScore(4);
        Rating r2 = new Rating(); r2.setScore(5);
        List<Rating> ratings = Arrays.asList(r1, r2);

        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);
        when(movieService.getMovieById(1L)).thenReturn(movie);

        double avg = ratingService.getAverageRatingForMovie(1L);
        assertEquals(4.5, avg, 0.001);
    }
}
