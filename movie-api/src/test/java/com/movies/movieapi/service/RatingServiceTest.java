package com.movies.movieapi.service;

import com.movies.movieapi.dto.AddRatingRequest;
import com.movies.movieapi.dto.RatingResponse;
import com.movies.movieapi.exception.InvalidRatingException;
import com.movies.movieapi.exception.MovieNotFoundException;
import com.movies.movieapi.model.Movie;
import com.movies.movieapi.model.Rating;
import com.movies.movieapi.repository.MovieRepository;
import com.movies.movieapi.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
    void addRatingPersistsAndReturnsResponse() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("user");
        request.setStars(5);
        request.setComment("good");

        Movie movie = new Movie();
        movie.setId(1L);

        Rating saved = new Rating();
        saved.setId(3L);
        saved.setMovie(movie);
        saved.setUserName("user");
        saved.setStars(5);
        saved.setComment("good");
        saved.setCreatedAt(LocalDateTime.now());

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(saved);

        RatingResponse response = ratingService.addRating(request);

        ArgumentCaptor<Rating> captor = ArgumentCaptor.forClass(Rating.class);
        verify(ratingRepository).save(captor.capture());
        Rating toSave = captor.getValue();
        assertEquals(movie, toSave.getMovie());
        assertEquals("user", response.getUserName());
        assertEquals(5, response.getStars());
        assertEquals("good", response.getComment());
        assertEquals(3L, response.getId());
    }

    @Test
    void addRatingThrowsWhenMovieIdNull() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(null);
        assertThrows(InvalidRatingException.class, () -> ratingService.addRating(request));
    }

    @Test
    void getRatingsByMovieIdThrowsWhenMissingMovie() {
        when(movieRepository.existsById(9L)).thenReturn(false);
        assertThrows(MovieNotFoundException.class, () -> ratingService.getRatingsByMovieId(9L));
    }

    @Test
    void getRatingsByMovieIdReturnsResponses() {
        Movie movie = new Movie();
        movie.setId(2L);
        Rating rating = new Rating();
        rating.setId(7L);
        rating.setMovie(movie);
        rating.setUserName("u");
        rating.setStars(4);
        rating.setComment("nice");
        rating.setCreatedAt(LocalDateTime.now());

        when(movieRepository.existsById(2L)).thenReturn(true);
        when(ratingRepository.findByMovieId(2L)).thenReturn(List.of(rating));

        List<RatingResponse> responses = ratingService.getRatingsByMovieId(2L);

        assertEquals(1, responses.size());
        RatingResponse response = responses.get(0);
        assertEquals(7L, response.getId());
        assertEquals("u", response.getUserName());
        assertEquals(4, response.getStars());
        assertEquals("nice", response.getComment());
    }
}
