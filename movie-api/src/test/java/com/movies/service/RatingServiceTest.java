package com.movies.service;

import com.movies.model.Rating;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class RatingServiceTest {

    @Mock
    private RatingRepository repository;

    @InjectMocks
    private RatingService service;

    @Test
    void testAddRating_Success() {
        Rating rating = new Rating(1L, 8.5, "Great movie");
        when(repository.save(any(Rating.class))).thenReturn(rating);
        
        Rating created = service.addRating(rating);
        assertNotNull(created);
        assertEquals(8.5, created.getScore());
    }

    @Test
    void testAddRating_InvalidScoreTooHigh() {
        Rating rating = new Rating(1L, 11.0, "Impossible score");
        assertThrows(IllegalArgumentException.class, () -> {
            service.addRating(rating);
        });
    }

    @Test
    void testAddRating_InvalidScoreNegative() {
        Rating rating = new Rating(1L, -1.0, "Negative score");
        assertThrows(IllegalArgumentException.class, () -> {
            service.addRating(rating);
        });
    }

    @Test
    void testGetRatingsByMovie() {
        Rating r1 = new Rating(1L, 9.0, "Good");
        Rating r2 = new Rating(1L, 8.0, "Nice");
        when(repository.findByMovieId(1L)).thenReturn(Arrays.asList(r1, r2));

        List<Rating> results = service.getRatingsByMovie(1L);
        assertEquals(2, results.size());
    }
}
