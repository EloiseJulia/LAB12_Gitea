package com.movies.service;

import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void shouldAddRatingToMovie() {
        // Arrange
        Long movieId = 1L;
        Movie movie = new Movie();
        movie.setId(movieId);
        
        Rating rating = new Rating();
        rating.setScore(5);
        rating.setComment("Great!");

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating);

        // Act
        // 注意：如果你的方法参数顺序不同，请调整这里
        Rating savedRating = ratingService.addRating(movieId, rating);

        // Assert
        assertNotNull(savedRating);
        assertEquals(5, savedRating.getScore());
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void shouldThrowExceptionWhenMovieNotFound() {
        // Arrange
        Long invalidId = 999L;
        when(movieRepository.findById(invalidId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            ratingService.addRating(invalidId, new Rating());
        });
    }
}
