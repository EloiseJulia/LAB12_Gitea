package com.movies.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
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
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    private RatingService ratingService;

    @BeforeEach
    void setUp() {
        ratingService = new RatingService(movieRepository, ratingRepository);
    }

    @Test
    @DisplayName("addRating saves rating when movie exists and stars valid")
    void addRating_success() {
        Movie movie = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        Rating saved = new Rating(movie, "alice", 5, "great", LocalDateTime.now());
        saved.setId(10L);
        when(ratingRepository.save(any(Rating.class))).thenReturn(saved);

        AddRatingRequest request = new AddRatingRequest(1L, "alice", 5, "great");

        RatingResponse response = ratingService.addRating(request);

        assertEquals(10L, response.getId());
        assertEquals("alice", response.getUserName());
        assertEquals(5, response.getStars());
        assertNotNull(response.getCreatedAt());
        verify(ratingRepository).save(any(Rating.class));
    }

    @Test
    @DisplayName("addRating throws when movie does not exist")
    void addRating_movieMissing_throws() {
        when(movieRepository.findById(anyLong())).thenReturn(Optional.empty());

        AddRatingRequest request = new AddRatingRequest(99L, "bob", 4, "nice");
        assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(request));
    }

    @Test
    @DisplayName("addRating throws when stars out of range")
    void addRating_invalidStars_throws() {
        Movie movie = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        AddRatingRequest request = new AddRatingRequest(1L, "alice", 6, "too high");

        assertThrows(InvalidRatingException.class, () -> ratingService.addRating(request));
    }

    @Test
    @DisplayName("getRatingsByMovieId throws when movie missing")
    void getRatingsByMovie_missing_throws() {
        when(movieRepository.existsById(5L)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> ratingService.getRatingsByMovieId(5L));
    }

    @Test
    @DisplayName("getRatingsByMovieId returns responses when movie exists")
    void getRatingsByMovie_success() {
        Movie movie = new Movie("Amelie", "Jean", 2001, "Romance");
        movie.setId(2L);
        when(movieRepository.existsById(2L)).thenReturn(true);
        when(ratingRepository.findByMovieId(2L)).thenReturn(
                List.of(new Rating(movie, "tom", 4, "good", LocalDateTime.now()))
        );

        List<RatingResponse> responses = ratingService.getRatingsByMovieId(2L);

        assertEquals(1, responses.size());
        assertEquals(4, responses.get(0).getStars());
    }
}
