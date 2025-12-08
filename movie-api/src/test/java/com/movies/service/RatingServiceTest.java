package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.InvalidRatingException;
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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {
    
    @Mock
    private MovieRepository movieRepository;
    
    @Mock
    private RatingRepository ratingRepository;
    
    @InjectMocks
    private RatingService ratingService;
    
    private Movie testMovie;
    private Rating testRating;
    private AddRatingRequest testRequest;
    
    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Test Movie");
        testMovie.setDirector("Test Director");
        testMovie.setReleaseYear(2020);
        testMovie.setGenre("Action");
        
        testRating = new Rating();
        testRating.setId(1L);
        testRating.setMovie(testMovie);
        testRating.setUserName("testuser");
        testRating.setStars(4);
        testRating.setComment("Great movie!");
        testRating.setCreatedAt(LocalDateTime.now());
        
        testRequest = new AddRatingRequest();
        testRequest.setMovieId(1L);
        testRequest.setUserName("testuser");
        testRequest.setStars(4);
        testRequest.setComment("Great movie!");
    }
    
    @Test
    @DisplayName("Should add rating successfully when all data is valid")
    void addRating_WithValidData_ShouldReturnRatingResponse() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.existsByMovieIdAndUserName(1L, "testuser")).thenReturn(false);
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);
        
        // Act
        RatingResponse result = ratingService.addRating(testRequest);
        
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getMovieId()).isEqualTo(1L);
        assertThat(result.getUserName()).isEqualTo("testuser");
        assertThat(result.getStars()).isEqualTo(4);
        
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).existsByMovieIdAndUserName(1L, "testuser");
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }
    
    @Test
    @DisplayName("Should throw MovieNotFoundException when movie does not exist")
    void addRating_WithNonExistentMovie_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        testRequest.setMovieId(999L);
        
        // Act & Assert
        assertThatThrownBy(() -> ratingService.addRating(testRequest))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("Movie with id 999 not found");
        
        verify(movieRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }
    
    @Test
    @DisplayName("Should throw InvalidRatingException when user already rated the movie")
    void addRating_WhenUserAlreadyRated_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.existsByMovieIdAndUserName(1L, "testuser")).thenReturn(true);
        
        // Act & Assert
        assertThatThrownBy(() -> ratingService.addRating(testRequest))
                .isInstanceOf(InvalidRatingException.class)
                .hasMessageContaining("User testuser has already rated this movie");
        
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).existsByMovieIdAndUserName(1L, "testuser");
        verify(ratingRepository, never()).save(any(Rating.class));
    }
    
    @Test
    @DisplayName("Should return ratings for movie when getRatingsByMovieId is called")
    void getRatingsByMovieId_WithValidMovie_ShouldReturnRatings() {
        // Arrange
        List<Rating> ratings = Arrays.asList(testRating);
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);
        
        // Act
        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);
        
        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getMovieId()).isEqualTo(1L);
        assertThat(result.get(0).getUserName()).isEqualTo("testuser");
        
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }
    
    @Test
    @DisplayName("Should throw MovieNotFoundException when movie does not exist in getRatingsByMovieId")
    void getRatingsByMovieId_WithNonExistentMovie_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);
        
        // Act & Assert
        assertThatThrownBy(() -> ratingService.getRatingsByMovieId(999L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("Movie with id 999 not found");
        
        verify(movieRepository, times(1)).existsById(999L);
        verify(ratingRepository, never()).findByMovieId(any());
    }
    
    @Test
    @DisplayName("Should delete rating when deleteRating is called with valid ID")
    void deleteRating_WithValidId_ShouldDeleteRating() {
        // Arrange
        when(ratingRepository.existsById(1L)).thenReturn(true);
        
        // Act
        ratingService.deleteRating(1L);
        
        // Assert
        verify(ratingRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).deleteById(1L);
    }
    
    @Test
    @DisplayName("Should capture correct rating data when saving")
    void addRating_ShouldCaptureCorrectData() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.existsByMovieIdAndUserName(1L, "testuser")).thenReturn(false);
        
        ArgumentCaptor<Rating> ratingCaptor = ArgumentCaptor.forClass(Rating.class);
        when(ratingRepository.save(ratingCaptor.capture())).thenReturn(testRating);
        
        // Act
        ratingService.addRating(testRequest);
        
        // Assert
        Rating capturedRating = ratingCaptor.getValue();
        assertThat(capturedRating.getMovie()).isEqualTo(testMovie);
        assertThat(capturedRating.getUserName()).isEqualTo("testuser");
        assertThat(capturedRating.getStars()).isEqualTo(4);
        assertThat(capturedRating.getComment()).isEqualTo("Great movie!");
    }
}