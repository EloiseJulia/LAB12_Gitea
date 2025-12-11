// movie-api/src/test/java/com/movies/movie_api/service/RatingServiceTest.java
package com.movies.movie_api.service;

import com.movies.movie_api.dto.AddRatingRequest;
import com.movies.movie_api.dto.RatingResponse;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingService ratingService;

    @Captor
    private ArgumentCaptor<Rating> ratingCaptor;

    private Movie movie;
    private AddRatingRequest request;

    @BeforeEach
    void setUp() {
        movie = new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance");
        movie.setId(1L);

        request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("Alice");
        request.setStars(4);
        request.setComment("Great movie!");
    }

    @Test
    void addRating_shouldSaveRatingAndReturnResponse_whenMovieExists() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        Rating savedRating = new Rating();
        savedRating.setId(100L);
        savedRating.setMovie(movie);
        savedRating.setUserName("Alice");
        savedRating.setStars(4);
        savedRating.setComment("Great movie!");
        savedRating.setCreatedAt(LocalDateTime.of(2025, 12, 11, 14, 41));
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        // Act
        RatingResponse response = ratingService.addRating(request);

        // Assert
        verify(ratingRepository).save(ratingCaptor.capture());
        Rating capturedRating = ratingCaptor.getValue();
        assertThat(capturedRating.getMovie()).isEqualTo(movie);
        assertThat(capturedRating.getUserName()).isEqualTo("Alice");
        assertThat(capturedRating.getStars()).isEqualTo(4);
        assertThat(capturedRating.getComment()).isEqualTo("Great movie!");
        assertThat(capturedRating.getCreatedAt()).isNotNull();

        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getUserName()).isEqualTo("Alice");
        assertThat(response.getStars()).isEqualTo(4);
        assertThat(response.getComment()).isEqualTo("Great movie!");
    }

    @Test
    void addRating_shouldThrowMovieNotFoundException_whenMovieDoesNotExist() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        request.setMovieId(999L);

        // Act & Assert
        assertThatThrownBy(() -> ratingService.addRating(request))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Movie with id 999 not found");
        verifyNoInteractions(ratingRepository);
    }

    @Test
    void getRatingsByMovieId_shouldReturnListOfResponses_whenRatingsExist() {
        // Arrange
        Rating rating1 = new Rating();
        rating1.setId(1L);
        rating1.setUserName("User1");
        rating1.setStars(5);
        rating1.setCreatedAt(LocalDateTime.now());

        Rating rating2 = new Rating();
        rating2.setId(2L);
        rating2.setUserName("User2");
        rating2.setStars(3);
        rating2.setCreatedAt(LocalDateTime.now());

        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));

        // Act
        List<RatingResponse> responses = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getUserName()).isEqualTo("User1");
        assertThat(responses.get(1).getStars()).isEqualTo(3);
    }

    @Test
    void getRatingsByMovieId_shouldThrowMovieNotFoundException_whenMovieDoesNotExist() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> ratingService.getRatingsByMovieId(999L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Movie with id 999 not found");
        verifyNoInteractions(ratingRepository);
    }
}