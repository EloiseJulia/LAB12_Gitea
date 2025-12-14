package com.movies.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.InvalidRatingException;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingService ratingService;

    private Movie inception;

    @BeforeEach
    void setUp() {
        inception = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        ReflectionTestUtils.setField(inception, "id", 1L);
    }

    @Test
    void addRatingSavesAndReturnsResponse() {
        AddRatingRequest request = new AddRatingRequest(1L, "Alice", 5, "Great!");
        when(movieRepository.findById(1L)).thenReturn(Optional.of(inception));

        Rating saved = new Rating();
        ReflectionTestUtils.setField(saved, "id", 100L);
        saved.setUserName("Alice");
        saved.setStars(5);
        saved.setComment("Great!");
        saved.setCreatedAt(LocalDateTime.now());

        when(ratingRepository.save(any(Rating.class))).thenReturn(saved);

        RatingResponse response = ratingService.addRating(request);
        assertEquals(100L, response.getId());
        assertEquals("Alice", response.getUserName());
        assertEquals(5, response.getStars());
    }

    @Test
    void addRatingThrowsWhenStarsOutOfRange() {
        AddRatingRequest request = new AddRatingRequest(1L, "Bob", 0, "bad");
        when(movieRepository.findById(1L)).thenReturn(Optional.of(inception));
        assertThrows(InvalidRatingException.class, () -> ratingService.addRating(request));
    }

    @Test
    void addRatingThrowsWhenMovieNotFound() {
        AddRatingRequest request = new AddRatingRequest(9L, "Bob", 4, "ok");
        when(movieRepository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(request));
    }
}
