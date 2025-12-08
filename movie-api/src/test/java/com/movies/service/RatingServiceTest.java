package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RatingServiceTest {

    @Mock
    private MovieRepository movieRepository;
    
    @Mock
    private RatingRepository ratingRepository;
    
    @InjectMocks
    private RatingService ratingService;
    
    private Movie testMovie;
    private Rating rating1;
    private Rating rating2;
    
    @BeforeEach
    void setUp() {
        testMovie = new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance");
        testMovie.setId(1L);
        
        rating1 = new Rating();
        rating1.setId(1L);
        rating1.setMovie(testMovie);
        rating1.setUserName("John");
        rating1.setStars(5);
        rating1.setComment("Great movie!");
        rating1.setCreatedAt(LocalDateTime.now());
        
        rating2 = new Rating();
        rating2.setId(2L);
        rating2.setMovie(testMovie);
        rating2.setUserName("Jane");
        rating2.setStars(4);
        rating2.setComment("Very good");
        rating2.setCreatedAt(LocalDateTime.now());
    }
    
    @Test
    void addRating_shouldSaveAndReturnRating() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("John");
        request.setStars(5);
        request.setComment("Great movie!");
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating1);
        
        // Act
        RatingResponse savedRating = ratingService.addRating(request);
        
        // Assert
        assertNotNull(savedRating);
        assertEquals("John", savedRating.getUserName());
        assertEquals(5, savedRating.getStars());
        assertEquals("Great movie!", savedRating.getComment());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }
    
    @Test
    void addRating_shouldThrowExceptionWhenMovieNotFound() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(999L);
        request.setUserName("John");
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
    void getRatingsByMovieId_shouldReturnAllRatingsForMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));
        
        // Act
        List<RatingResponse> ratings = ratingService.getRatingsByMovieId(1L);
        
        // Assert
        assertEquals(2, ratings.size());
        assertEquals("John", ratings.get(0).getUserName());
        assertEquals("Jane", ratings.get(1).getUserName());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }
    
    @Test
    void getRatingsByMovieId_shouldThrowExceptionWhenMovieNotFound() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.getRatingsByMovieId(999L);
        });
        verify(movieRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).findByMovieId(999L);
    }
}