package com.movie.service;

import com.movie.dto.AddRatingRequest;
import com.movie.dto.RatingResponse;
import com.movie.exception.MovieNotFoundException;
import com.movie.model.Movie;
import com.movie.model.Rating;
import com.movie.repository.MovieRepository;
import com.movie.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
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
    
    private Movie movie;
    
    @BeforeEach
    void setUp() {
        movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
    }
    
    @Test
    void addRating_WithValidRequest_ShouldCreateAndReturnRating() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("TestUser");
        request.setStars(5);
        request.setComment("Great movie!");
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> {
            Rating rating = invocation.getArgument(0);
            rating.setId(1L);
            return rating;
        });
        
        // Act
        RatingResponse response = ratingService.addRating(request);
        
        // Assert
        assertNotNull(response);
        assertEquals("TestUser", response.getUserName());
        assertEquals(5, response.getStars());
        assertEquals("Great movie!", response.getComment());
        assertEquals(1L, response.getMovieId());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }
    
    @Test
    void addRating_WithNonExistentMovie_ShouldThrowMovieNotFoundException() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(999L);
        request.setUserName("TestUser");
        request.setStars(5);
        
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(request);
        });
        verify(movieRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }
    
    @Test
    void getRatingsByMovieId_WithValidMovie_ShouldReturnRatings() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieIdOrderByCreatedAtDesc(1L))
            .thenReturn(Collections.emptyList());
        
        // Act
        var ratings = ratingService.getRatingsByMovieId(1L);
        
        // Assert
        assertNotNull(ratings);
        assertTrue(ratings.isEmpty());
        verify(movieRepository, times(1)).existsById(1L);
    }
}