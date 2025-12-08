package com.movies.service;

import com.movies.dto.RatingDTO;
import com.movies.exception.DuplicateResourceException;
import com.movies.exception.InvalidRatingException;
import com.movies.exception.ResourceNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.model.User;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import com.movies.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RatingService Unit Tests")
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RatingService ratingService;

    private Movie testMovie;
    private User testUser;
    private Rating testRating;
    private RatingDTO testRatingDTO;

    @BeforeEach
    void setUp() {
        testMovie = Movie.builder()
                .id(1L)
                .title("Inception")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .build();

        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("password")
                .role(User.Role.USER)
                .build();

        testRating = Rating.builder()
                .id(1L)
                .score(9)
                .comment("Amazing movie!")
                .movie(testMovie)
                .user(testUser)
                .createdAt(LocalDateTime.now())
                .build();

        testRatingDTO = RatingDTO.builder()
                .movieId(1L)
                .score(9)
                .comment("Amazing movie!")
                .build();
    }

    @Test
    @DisplayName("Should return all ratings for a movie")
    void getRatingsByMovieId_WhenMovieExists_ShouldReturnRatings() {
        // Arrange
        Rating rating2 = Rating.builder()
                .id(2L)
                .score(8)
                .comment("Great film")
                .movie(testMovie)
                .user(testUser)
                .createdAt(LocalDateTime.now())
                .build();

        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(testRating, rating2));

        // Act
        List<RatingDTO> result = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getScore()).isEqualTo(9);
        assertThat(result.get(1).getScore()).isEqualTo(8);
    }

    @Test
    @DisplayName("Should throw exception when getting ratings for non-existent movie")
    void getRatingsByMovieId_WhenMovieNotExists_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> ratingService.getRatingsByMovieId(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should create rating successfully")
    void createRating_WithValidData_ShouldCreateRating() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(ratingRepository.existsByMovieIdAndUserId(1L, 1L)).thenReturn(false);
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        // Act
        RatingDTO result = ratingService.createRating(testRatingDTO, "testuser");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getScore()).isEqualTo(9);
        assertThat(result.getComment()).isEqualTo("Amazing movie!");
        verify(ratingRepository).save(any(Rating.class));
    }

    @Test
    @DisplayName("Should throw exception for invalid score below minimum")
    void createRating_WithScoreBelowMinimum_ShouldThrowException() {
        // Arrange
        RatingDTO invalidDTO = RatingDTO.builder()
                .movieId(1L)
                .score(0)
                .comment("Invalid")
                .build();

        // Act & Assert
        assertThatThrownBy(() -> ratingService.createRating(invalidDTO, "testuser"))
                .isInstanceOf(InvalidRatingException.class)
                .hasMessageContaining("Score must be between 1 and 10");
    }

    @Test
    @DisplayName("Should throw exception for invalid score above maximum")
    void createRating_WithScoreAboveMaximum_ShouldThrowException() {
        // Arrange
        RatingDTO invalidDTO = RatingDTO.builder()
                .movieId(1L)
                .score(11)
                .comment("Invalid")
                .build();

        // Act & Assert
        assertThatThrownBy(() -> ratingService.createRating(invalidDTO, "testuser"))
                .isInstanceOf(InvalidRatingException.class)
                .hasMessageContaining("Score must be between 1 and 10");
    }

    @Test
    @DisplayName("Should throw exception when user already rated the movie")
    void createRating_WhenUserAlreadyRated_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(ratingRepository.existsByMovieIdAndUserId(1L, 1L)).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> ratingService.createRating(testRatingDTO, "testuser"))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already rated");
    }

    @Test
    @DisplayName("Should update rating successfully")
    void updateRating_WithValidData_ShouldUpdateRating() {
        // Arrange
        RatingDTO updateDTO = RatingDTO.builder()
                .score(10)
                .comment("Updated: Even better on rewatch!")
                .build();

        when(ratingRepository.findById(1L)).thenReturn(Optional.of(testRating));
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        // Act
        RatingDTO result = ratingService.updateRating(1L, updateDTO, "testuser");

        // Assert
        assertThat(result).isNotNull();
        verify(ratingRepository).save(any(Rating.class));
    }

    @Test
    @DisplayName("Should delete rating successfully")
    void deleteRating_WhenRatingExists_ShouldDeleteRating() {
        // Arrange
        when(ratingRepository.findById(1L)).thenReturn(Optional.of(testRating));
        doNothing().when(ratingRepository).delete(testRating);

        // Act
        ratingService.deleteRating(1L, "testuser");

        // Assert
        verify(ratingRepository).delete(testRating);
    }

    @Test
    @DisplayName("Should return average rating for movie")
    void getAverageRating_WhenMovieHasRatings_ShouldReturnAverage() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.getAverageRatingByMovieId(1L)).thenReturn(8.5);

        // Act
        Double result = ratingService.getAverageRating(1L);

        // Assert
        assertThat(result).isEqualTo(8.5);
    }

    @Test
    @DisplayName("Should return zero when movie has no ratings")
    void getAverageRating_WhenMovieHasNoRatings_ShouldReturnZero() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.getAverageRatingByMovieId(1L)).thenReturn(null);

        // Act
        Double result = ratingService.getAverageRating(1L);

        // Assert
        assertThat(result).isEqualTo(0.0);
    }
}

