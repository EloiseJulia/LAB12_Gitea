package com.movies.service;

import com.movies.model.Rating;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RatingServiceTest {

    @Mock
    private RatingRepository repository;

    @InjectMocks
    private RatingService service;

    @Test
    void addRating_ShouldSucceed_WhenScoreIsValid() {
        Rating rating = new Rating(null, 5, "Great", null);
        when(repository.save(any(Rating.class))).thenReturn(rating);
        Rating saved = service.addRating(rating);
        assertEquals(5, saved.getScore());
    }

    @Test
    void addRating_ShouldThrow_WhenScoreTooLow() {
        Rating rating = new Rating(null, 0, "Bad", null);
        assertThrows(IllegalArgumentException.class, () -> service.addRating(rating));
    }

    @Test
    void addRating_ShouldThrow_WhenScoreTooHigh() {
        Rating rating = new Rating(null, 6, "Bad", null);
        assertThrows(IllegalArgumentException.class, () -> service.addRating(rating));
    }
}
