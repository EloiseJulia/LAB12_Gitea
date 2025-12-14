package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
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
    @DisplayName("Should save rating and return response when movie exists")
    void addRating_ShouldReturnResponse_WhenMovieExists() {
        Long movieId = 1L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        request.setStars(5); 
        request.setComment("Great!");
        request.setUserName("TestUser");

        Movie movie = new Movie();
        movie.setId(movieId);

        Rating savedRating = new Rating();
        savedRating.setId(100L);
        savedRating.setStars(5); 
        savedRating.setComment("Great!");
        savedRating.setUserName("TestUser");
        savedRating.setMovie(movie);
        savedRating.setCreatedAt(LocalDateTime.now());

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
 
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        RatingResponse response = ratingService.addRating(request);

        assertNotNull(response);
        assertNotNull(response.getId());

        assertEquals(5, response.getStars());
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    @DisplayName("Should throw exception when trying to rate a non-existent movie")
    void addRating_ShouldThrowException_WhenMovieNotFound() {
        // Arrange
        Long movieId = 99L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> ratingService.addRating(request));
      
        verify(ratingRepository, never()).save(any());
    }
}