package com.movies.service;

import com.movies.dto.RatingDTO;
import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.exception.MovieNotFoundException;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {
    
    @Mock private RatingRepository ratingRepository;
    @Mock private MovieRepository movieRepository;
    @InjectMocks private RatingService ratingService;
    
    @Test
    void addRatingToMovie_ValidData_SavesRating() {
        Long movieId = 1L;
        Movie movie = Movie.builder().id(movieId).title("Test Movie").build();
        RatingDTO ratingDTO = RatingDTO.builder()
                .score(9)
                .comment("Great")
                .reviewerName("John")
                .build();
        
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(
            Rating.builder().id(1L).score(9).comment("Great").reviewerName("John").movie(movie).build()
        );
        
        RatingDTO result = ratingService.addRatingToMovie(movieId, ratingDTO);
        
        assertNotNull(result);
        assertEquals(9, result.getScore());
        assertEquals("John", result.getReviewerName());
        verify(ratingRepository).save(any(Rating.class));
    }
    
    @Test
    void addRatingToMovie_InvalidMovieId_ThrowsException() {
        Long invalidMovieId = 999L;
        RatingDTO ratingDTO = RatingDTO.builder().score(9).comment("Test").reviewerName("Test").build();
        
        when(movieRepository.findById(invalidMovieId)).thenReturn(Optional.empty());
        
        assertThrows(MovieNotFoundException.class, () -> 
            ratingService.addRatingToMovie(invalidMovieId, ratingDTO));
    }
    
    @Test
    void addRatingToMovie_InvalidScore_ThrowsException() {
        Long movieId = 1L;
        Movie movie = Movie.builder().id(movieId).build();
        RatingDTO invalidRating = RatingDTO.builder()
                .score(11) // Invalid
                .comment("Test")
                .reviewerName("Test")
                .build();
        
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        
        assertThrows(IllegalArgumentException.class, () ->
            ratingService.addRatingToMovie(movieId, invalidRating));
    }
    
    @Test
    void deleteRating_ExistingId_DeletesSuccessfully() {
        Long ratingId = 1L;
        when(ratingRepository.existsById(ratingId)).thenReturn(true);
        
        ratingService.deleteRating(ratingId);
        
        verify(ratingRepository).deleteById(ratingId);
    }
    
    @Test
    void deleteRating_NonExistingId_ThrowsException() {
        Long invalidId = 999L;
        when(ratingRepository.existsById(invalidId)).thenReturn(false);
        
        assertThrows(IllegalArgumentException.class, () -> ratingService.deleteRating(invalidId));
        verify(ratingRepository, never()).deleteById(invalidId);
    }
}