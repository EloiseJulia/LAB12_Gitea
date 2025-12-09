package com.movies.service;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.exception.MovieNotFoundException;
import com.movies.exception.RatingNotFoundException;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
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
    
    private Movie movie;
    private Rating rating1;
    private Rating rating2;
    
    @BeforeEach
    void setUp() {
        movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
        
        rating1 = new Rating(5, "Amazing movie!", movie);
        rating1.setId(1L);
        
        rating2 = new Rating(4, "Good special effects", movie);
        rating2.setId(2L);
    }
    
    @Test
    void getRatingsByMovieId_ShouldReturnRatings() {
        List<Rating> expectedRatings = Arrays.asList(rating1, rating2);
        when(ratingRepository.findByMovieId(1L)).thenReturn(expectedRatings);
        
        List<Rating> actualRatings = ratingService.getRatingsByMovieId(1L);
        
        assertEquals(2, actualRatings.size());
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }
    
    @Test
    void getRatingById_WithValidId_ShouldReturnRating() {
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(rating1));
        
        Rating foundRating = ratingService.getRatingById(1L);
        
        assertNotNull(foundRating);
        assertEquals(5, foundRating.getScore());
        assertEquals("Amazing movie!", foundRating.getComment());
        verify(ratingRepository, times(1)).findById(1L);
    }
    
    @Test
    void getRatingById_WithInvalidId_ShouldThrowException() {
        when(ratingRepository.findById(999L)).thenReturn(Optional.empty());
        
        assertThrows(RatingNotFoundException.class, () -> {
            ratingService.getRatingById(999L);
        });
        verify(ratingRepository, times(1)).findById(999L);
    }
    
    @Test
    void addRatingToMovie_WithValidData_ShouldReturnCreatedRating() {
        Rating newRating = new Rating(5, "Excellent!", movie);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(newRating);
        
        Rating createdRating = ratingService.addRatingToMovie(1L, newRating);
        
        assertNotNull(createdRating);
        assertEquals(5, createdRating.getScore());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }
    
    @Test
    void addRatingToMovie_WithInvalidMovieId_ShouldThrowException() {
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRatingToMovie(999L, rating1);
        });
        verify(movieRepository, times(1)).findById(999L);
    }
    
    @Test
    void addRatingToMovie_WithScoreBelowMinimum_ShouldThrowException() {
        Rating invalidRating = new Rating(0, "Too low score", movie);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        
        assertThrows(IllegalArgumentException.class, () -> {
            ratingService.addRatingToMovie(1L, invalidRating);
        });
        verify(movieRepository, times(1)).findById(1L);
    }
}
