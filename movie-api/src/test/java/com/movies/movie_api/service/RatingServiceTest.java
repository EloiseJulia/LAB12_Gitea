package com.movies.movie_api.service;

import com.movies.movie_api.dto.AddRatingRequest;
import com.movies.movie_api.dto.RatingResponse;
import com.movies.movie_api.exception.InvalidRatingException;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;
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
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RatingService Unit Tests")
class RatingServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingService ratingService;

    private Movie testMovie;
    private Rating testRating;
    private AddRatingRequest validRequest;

    @BeforeEach
    void setUp() {
        testMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovie.setId(1L);

        testRating = new Rating(testMovie, "Charlie", 5, "Mind-blowing!");
        testRating.setId(1L);
        testRating.setCreatedAt(LocalDateTime.now());

        validRequest = new AddRatingRequest();
        validRequest.setMovieId(1L);
        validRequest.setUserName("Charlie");
        validRequest.setStars(5);
        validRequest.setComment("Mind-blowing!");
    }

    @Test
    @DisplayName("Should add rating successfully when movie exists")
    void addRating_WhenMovieExists_ShouldSaveAndReturnRating() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        // Act
        RatingResponse result = ratingService.addRating(validRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUserName()).isEqualTo("Charlie");
        assertThat(result.getStars()).isEqualTo(5);
        assertThat(result.getComment()).isEqualTo("Mind-blowing!");

        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when adding rating to non-existent movie")
    void addRating_WhenMovieDoesNotExist_ShouldThrowException() {
        // Arrange
        validRequest.setMovieId(999L);
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> ratingService.addRating(validRequest))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("Movie with id 999 not found");

        verify(movieRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    @DisplayName("Should set creation timestamp when adding rating")
    void addRating_ShouldSetCreationTimestamp() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        ArgumentCaptor<Rating> ratingCaptor = ArgumentCaptor.forClass(Rating.class);
        when(ratingRepository.save(ratingCaptor.capture())).thenReturn(testRating);

        LocalDateTime beforeAdd = LocalDateTime.now().minusSeconds(1);

        // Act
        ratingService.addRating(validRequest);

        LocalDateTime afterAdd = LocalDateTime.now().plusSeconds(1);

        // Assert
        Rating capturedRating = ratingCaptor.getValue();
        assertThat(capturedRating.getCreatedAt()).isNotNull();
        assertThat(capturedRating.getCreatedAt()).isAfter(beforeAdd);
        assertThat(capturedRating.getCreatedAt()).isBefore(afterAdd);
    }

    @Test
    @DisplayName("Should return all ratings for a movie")
    void getRatingsByMovieId_WhenMovieExists_ShouldReturnAllRatings() {
        // Arrange
        Rating rating2 = new Rating(testMovie, "Dave", 4, "Great movie");
        rating2.setId(2L);
        rating2.setCreatedAt(LocalDateTime.now());

        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(testRating, rating2));

        // Act
        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getUserName()).isEqualTo("Charlie");
        assertThat(result.get(0).getStars()).isEqualTo(5);
        assertThat(result.get(1).getUserName()).isEqualTo("Dave");
        assertThat(result.get(1).getStars()).isEqualTo(4);

        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("Should return empty list when movie has no ratings")
    void getRatingsByMovieId_WhenMovieHasNoRatings_ShouldReturnEmptyList() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());

        // Act
        List<RatingResponse> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertThat(result).isEmpty();
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when getting ratings for non-existent movie")
    void getRatingsByMovieId_WhenMovieDoesNotExist_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> ratingService.getRatingsByMovieId(999L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("Movie with id 999 not found");

        verify(movieRepository, times(1)).existsById(999L);
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }

    @Test
    @DisplayName("Should preserve all rating fields when saving")
    void addRating_ShouldPreserveAllFields() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        ArgumentCaptor<Rating> ratingCaptor = ArgumentCaptor.forClass(Rating.class);
        when(ratingRepository.save(ratingCaptor.capture())).thenReturn(testRating);

        // Act
        ratingService.addRating(validRequest);

        // Assert
        Rating capturedRating = ratingCaptor.getValue();
        assertThat(capturedRating.getMovie()).isEqualTo(testMovie);
        assertThat(capturedRating.getUserName()).isEqualTo("Charlie");
        assertThat(capturedRating.getStars()).isEqualTo(5);
        assertThat(capturedRating.getComment()).isEqualTo("Mind-blowing!");
        assertThat(capturedRating.getCreatedAt()).isNotNull();
    }
}
