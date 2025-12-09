package com.movies.movie_api.service;

import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;
import com.movies.movie_api.exception.InvalidRatingException;
import com.movies.movie_api.exception.MovieNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RatingServiceTests {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    public void addRating_Success() {
        // Arrange
        Long movieId = 1L;
        Movie movie = new Movie();
        movie.setId(movieId);
        movie.setTitle("Inception");

        Rating rating = new Rating();
        rating.setMovie(movie);
        rating.setScore(5);
        rating.setComment("Excellent!");

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating);

        // Act
        Rating savedRating = ratingService.addRating(movieId, rating);

        // Assert
        assertThat(savedRating.getScore()).isEqualTo(5);
        assertThat(savedRating.getMovie().getId()).isEqualTo(movieId);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    public void addRating_MovieNotFound() {
        // Arrange
        Long movieId = 999L;
        Rating rating = new Rating();
        rating.setScore(4);

        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(movieId, rating);
        });
    }

    @Test
    public void addRating_InvalidRatingTooLow() {
        // Arrange
        Long movieId = 1L;
        Movie movie = new Movie();
        movie.setId(movieId);

        Rating rating = new Rating();
        rating.setScore(0); // Invalid: below 1

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> {
            ratingService.addRating(movieId, rating);
        });
    }

    @Test
    public void addRating_InvalidRatingTooHigh() {
        // Arrange
        Long movieId = 1L;
        Movie movie = new Movie();
        movie.setId(movieId);

        Rating rating = new Rating();
        rating.setScore(6); // Invalid: above 5

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        // Act & Assert
        assertThrows(InvalidRatingException.class, () -> {
            ratingService.addRating(movieId, rating);
        });
    }
}
