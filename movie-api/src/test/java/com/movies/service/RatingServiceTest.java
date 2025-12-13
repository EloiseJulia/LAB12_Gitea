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

    private Movie movie1;
    private Rating rating1;
    private Rating rating2;

    @BeforeEach
    void setUp() {
        movie1 = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie1.setId(1L);
        
        rating1 = new Rating();
        rating1.setId(1L);
        rating1.setUserName("Alice");
        rating1.setStars(5);
        rating1.setComment("Amazing movie!");
        rating1.setCreatedAt(LocalDateTime.of(2024, 1, 1, 10, 30));
        rating1.setMovie(movie1);
        
        rating2 = new Rating();
        rating2.setId(2L);
        rating2.setUserName("Bob");
        rating2.setStars(3);
        rating2.setComment("Good but confusing");
        rating2.setCreatedAt(LocalDateTime.of(2024, 1, 2, 14, 45));
        rating2.setMovie(movie1);
    }

    @Test
    void addRating_WithValidRequest_ShouldSaveAndReturnRating() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("Charlie");
        request.setStars(4);
        request.setComment("Great cinematography");

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> {
            Rating rating = invocation.getArgument(0);
            rating.setId(3L); // 模拟保存后生成ID
            rating.setCreatedAt(LocalDateTime.now());
            return rating;
        });

        // Act
        RatingResponse response = ratingService.addRating(request);

        // Assert
        assertNotNull(response);
        assertEquals(3L, response.getId());
        assertEquals("Charlie", response.getUserName());
        assertEquals(4, response.getStars());
        assertEquals("Great cinematography", response.getComment());
        assertNotNull(response.getCreatedAt());
        
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void addRating_WithInvalidMovieId_ShouldThrowException() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(99L);
        request.setUserName("Charlie");
        request.setStars(4);

        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
            MovieNotFoundException.class,
            () -> ratingService.addRating(request)
        );
        
        assertEquals("Movie with id 99 not found", exception.getMessage());
        verify(movieRepository, times(1)).findById(99L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    void getRatingsByMovieId_WithValidMovieId_ShouldReturnRatings() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));

        // Act
        List<RatingResponse> ratings = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(ratings);
        assertEquals(2, ratings.size());
        
        RatingResponse response1 = ratings.get(0);
        assertEquals(1L, response1.getId());
        assertEquals("Alice", response1.getUserName());
        assertEquals(5, response1.getStars());
        assertEquals("Amazing movie!", response1.getComment());
        
        RatingResponse response2 = ratings.get(1);
        assertEquals(2L, response2.getId());
        assertEquals("Bob", response2.getUserName());
        assertEquals(3, response2.getStars());
        
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    void getRatingsByMovieId_WithInvalidMovieId_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
            MovieNotFoundException.class,
            () -> ratingService.getRatingsByMovieId(99L)
        );
        
        assertEquals("Movie with id 99 not found", exception.getMessage());
        verify(movieRepository, times(1)).existsById(99L);
        verify(ratingRepository, never()).findByMovieId(any());
    }

    @Test
    void getRatingsByMovieId_WithNoRatings_ShouldReturnEmptyList() {
        // Arrange
        when(movieRepository.existsById(2L)).thenReturn(true);
        when(ratingRepository.findByMovieId(2L)).thenReturn(List.of());

        // Act
        List<RatingResponse> ratings = ratingService.getRatingsByMovieId(2L);

        // Assert
        assertNotNull(ratings);
        assertTrue(ratings.isEmpty());
        
        verify(movieRepository, times(1)).existsById(2L);
        verify(ratingRepository, times(1)).findByMovieId(2L);
    }
}