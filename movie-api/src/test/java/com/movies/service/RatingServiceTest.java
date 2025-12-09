package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@DisplayName("RatingService Unit Tests")
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    private Movie testMovie;
    private Rating testRating;
    private AddRatingRequest validRequest;

    @BeforeEach
    void setUp() {
        testMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovie.setId(1L);
        testMovie.setRatings(new ArrayList<>());

        testRating = new Rating(testMovie, "John Doe", 5, "Amazing movie!", LocalDateTime.now());
        testRating.setId(1L);

        validRequest = new AddRatingRequest();
        validRequest.setMovieId(1L);
        validRequest.setUserName("John Doe");
        validRequest.setStars(5);
        validRequest.setComment("Amazing movie!");
    }

    @Test
    @DisplayName("Should successfully add rating when movie exists")
    void testAddRating_Success() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        RatingResponse result = ratingService.addRating(validRequest);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Doe", result.getUserName());
        assertEquals(5, result.getStars());
        assertEquals("Amazing movie!", result.getComment());
        assertNotNull(result.getCreatedAt());

        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));

        ArgumentCaptor<Rating> ratingCaptor = ArgumentCaptor.forClass(Rating.class);
        verify(ratingRepository).save(ratingCaptor.capture());
        Rating savedRating = ratingCaptor.getValue();
        
        assertEquals(testMovie, savedRating.getMovie());
        assertEquals("John Doe", savedRating.getUserName());
        assertEquals(5, savedRating.getStars());
        assertEquals("Amazing movie!", savedRating.getComment());
        assertNotNull(savedRating.getCreatedAt());
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when adding rating to non-existent movie")
    void testAddRating_MovieNotFound() {
        Long nonExistentId = 999L;
        validRequest.setMovieId(nonExistentId);
        when(movieRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        MovieNotFoundException exception = assertThrows(
            MovieNotFoundException.class,
            () -> ratingService.addRating(validRequest)
        );

        assertEquals("Movie with id 999 not found", exception.getMessage());
        verify(movieRepository, times(1)).findById(nonExistentId);
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    @DisplayName("Should successfully add rating with null comment")
    void testAddRating_NullComment() {
        validRequest.setComment(null);
        Rating ratingWithoutComment = new Rating(testMovie, "Jane", 4, null, LocalDateTime.now());
        ratingWithoutComment.setId(2L);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(ratingWithoutComment);

        RatingResponse result = ratingService.addRating(validRequest);

        assertNotNull(result);
        assertEquals("Jane", result.getUserName());
        assertEquals(4, result.getStars());
        assertNull(result.getComment());
        
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    @DisplayName("Should return all ratings for a movie when ratings exist")
    void testGetRatingsByMovieId_Success() {
        Rating rating1 = new Rating(testMovie, "User1", 5, "Great!", LocalDateTime.now());
        rating1.setId(1L);
        Rating rating2 = new Rating(testMovie, "User2", 4, "Good", LocalDateTime.now());
        rating2.setId(2L);
        Rating rating3 = new Rating(testMovie, "User3", 5, "Excellent", LocalDateTime.now());
        rating3.setId(3L);
        
        List<Rating> ratings = Arrays.asList(rating1, rating2, rating3);
        
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        assertNotNull(result);
        assertEquals(3, result.size());
        
        assertEquals("User1", result.get(0).getUserName());
        assertEquals(5, result.get(0).getStars());
        
        assertEquals("User2", result.get(1).getUserName());
        assertEquals(4, result.get(1).getStars());
        
        assertEquals("User3", result.get(2).getUserName());
        assertEquals(5, result.get(2).getStars());
        
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("Should return empty list when movie has no ratings")
    void testGetRatingsByMovieId_EmptyList() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());

        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when getting ratings for non-existent movie")
    void testGetRatingsByMovieId_MovieNotFound() {
        Long nonExistentId = 999L;
        when(movieRepository.existsById(nonExistentId)).thenReturn(false);

        MovieNotFoundException exception = assertThrows(
            MovieNotFoundException.class,
            () -> ratingService.getRatingsByMovieId(nonExistentId)
        );

        assertEquals("Movie with id 999 not found", exception.getMessage());
        verify(movieRepository, times(1)).existsById(nonExistentId);
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }

    @Test
    @DisplayName("Should automatically set createdAt timestamp when adding rating")
    void testAddRating_CreatedAtAutoSet() {
        LocalDateTime beforeTest = LocalDateTime.now().minusSeconds(1);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        RatingResponse result = ratingService.addRating(validRequest);
        
        LocalDateTime afterTest = LocalDateTime.now().plusSeconds(1);

        assertNotNull(result.getCreatedAt());
        assertTrue(result.getCreatedAt().isAfter(beforeTest) || result.getCreatedAt().isEqual(beforeTest));
        assertTrue(result.getCreatedAt().isBefore(afterTest) || result.getCreatedAt().isEqual(afterTest));
        
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }
}