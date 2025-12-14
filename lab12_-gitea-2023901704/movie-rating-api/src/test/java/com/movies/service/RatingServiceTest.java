package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RatingServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void shouldAddRatingSuccessfully() {
        // Arrange
        Long movieId = 1L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        request.setStars(5);
        request.setUserName("JohnDoe");
        request.setComment("Great!");

        Movie movie = new Movie();
        movie.setId(movieId);

        Rating savedRating = new Rating();
        savedRating.setId(100L);
        savedRating.setMovie(movie);
        savedRating.setStars(5);
        savedRating.setUserName("JohnDoe");
        savedRating.setComment("Great!");

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        // Act
        RatingResponse response = ratingService.addRating(request);

        // Assert
        assertNotNull(response);
        assertEquals(5, response.getStars());
        assertEquals("JohnDoe", response.getUserName());
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void shouldThrowExceptionWhenAddingRatingToUnknownMovie() {
        // Arrange
        Long unknownMovieId = 999L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(unknownMovieId);

        when(movieRepository.findById(unknownMovieId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(request);
        });
        
        // Verify save is NEVER called
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void shouldReturnRatingsForMovie() {
        // Arrange
        Long movieId = 1L;
        Movie movie = new Movie();
        movie.setId(movieId);

        Rating rating = new Rating();
        rating.setStars(4);
        rating.setUserName("Alice");

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(movieId)).thenReturn(Collections.singletonList(rating));

        // Act
        List<RatingResponse> responses = ratingService.getRatingsByMovieId(movieId);

        // Assert
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("Alice", responses.get(0).getUserName());
    }
}