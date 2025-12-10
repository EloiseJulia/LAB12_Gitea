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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RatingService Unit Tests")
public class RatingServiceTest {

    @InjectMocks
    private RatingService ratingService;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    private Movie mockMovie;
    private Rating mockRating;

    @BeforeEach
    void setUp() {
        mockMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        mockMovie.setId(5L);

        mockRating = new Rating();
        mockRating.setId(1L);
        mockRating.setMovie(mockMovie);
        mockRating.setStars(4);
        mockRating.setUserName("TestUser");
        mockRating.setComment("Good movie.");
        mockRating.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("GIVEN valid request WHEN addRating THEN save new Rating and return Response")
    void addRating_ShouldSaveAndReturnResponse() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(5L);
        request.setUserName("NewUser");
        request.setStars(5);
        request.setComment("Excellent!");

        Rating savedRating = new Rating();
        savedRating.setId(100L);
        savedRating.setStars(request.getStars());
        savedRating.setUserName(request.getUserName());
        savedRating.setComment(request.getComment());
        savedRating.setMovie(mockMovie);
        savedRating.setCreatedAt(LocalDateTime.now());

        when(movieRepository.findById(5L)).thenReturn(Optional.of(mockMovie));

        ArgumentCaptor<Rating> ratingCaptor = ArgumentCaptor.forClass(Rating.class);
        when(ratingRepository.save(ratingCaptor.capture())).thenReturn(savedRating);

        RatingResponse result = ratingService.addRating(request);

        Rating capturedRating = ratingCaptor.getValue();
        assertEquals(5, capturedRating.getStars(), "Captured Rating Stars should match request stars (5)");
        assertEquals("NewUser", capturedRating.getUserName());
        assertEquals(mockMovie, capturedRating.getMovie());

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(5, result.getStars(), "Response Stars should match the saved Rating stars (5)");

        verify(movieRepository, times(1)).findById(5L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    @DisplayName("GIVEN non-existent movie ID WHEN addRating THEN throw MovieNotFoundException")
    void addRating_ShouldThrowException_WhenMovieNotFound() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(99L);
        request.setUserName("User");
        request.setStars(5);
        request.setComment("Test");

        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(request);
        }, "Should throw MovieNotFoundException for non-existent movie");

        verify(movieRepository, times(1)).findById(99L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    @DisplayName("GIVEN movie with ratings WHEN getRatingsByMovieId THEN return list of RatingResponses")
    void getRatingsByMovieId_ShouldReturnListOfResponses_WhenRatingsExist() {
        Rating rating2 = new Rating();
        rating2.setId(2L);
        rating2.setMovie(mockMovie);
        rating2.setStars(5);

        List<Rating> ratings = Arrays.asList(mockRating, rating2);

        when(movieRepository.existsById(5L)).thenReturn(true);
        when(ratingRepository.findByMovieId(5L)).thenReturn(ratings);

        List<RatingResponse> result = ratingService.getRatingsByMovieId(5L);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(4, result.get(0).getStars());
        assertEquals(5, result.get(1).getStars());

        verify(movieRepository, times(1)).existsById(5L);
        verify(ratingRepository, times(1)).findByMovieId(5L);
    }

    @Test
    @DisplayName("GIVEN movie with no ratings WHEN getRatingsByMovieId THEN return empty list")
    void getRatingsByMovieId_ShouldReturnEmptyList_WhenNoRatingsExist() {
        when(movieRepository.existsById(5L)).thenReturn(true);
        when(ratingRepository.findByMovieId(5L)).thenReturn(Collections.emptyList());

        List<RatingResponse> result = ratingService.getRatingsByMovieId(5L);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(movieRepository, times(1)).existsById(5L);
        verify(ratingRepository, times(1)).findByMovieId(5L);
    }

    @Test
    @DisplayName("GIVEN non-existent movie ID WHEN getRatingsByMovieId THEN throw MovieNotFoundException")
    void getRatingsByMovieId_ShouldThrowException_WhenMovieDoesNotExist() {
        when(movieRepository.existsById(99L)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.getRatingsByMovieId(99L);
        }, "Should throw MovieNotFoundException when movie does not exist");

        verify(movieRepository, times(1)).existsById(99L);
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }
}