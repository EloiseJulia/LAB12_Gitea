package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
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
    void addRating_ShouldSaveAndReturnRating() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("User");
        request.setStars(5);
        request.setComment("Great!");

        Movie movie = new Movie();
        movie.setId(1L);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        
        // Mock saving logic
        Rating savedRating = new Rating(movie, "User", 5, "Great!");
        savedRating.setId(100L);
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        // Act
        RatingResponse response = ratingService.addRating(request);

        // Assert
        assertNotNull(response);
        assertEquals(5, response.getStars());
        assertEquals("User", response.getUserName());
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }
}