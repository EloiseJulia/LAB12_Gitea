package com.movies.demo.service;

import com.movies.demo.dto.AddRatingRequest;
import com.movies.demo.dto.RatingResponse;
import com.movies.demo.exception.MovieNotFoundException;
import com.movies.demo.model.Movie;
import com.movies.demo.model.Rating;
import com.movies.demo.repository.MovieRepository;
import com.movies.demo.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
public class RatingServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    private RatingService ratingService;

    @BeforeEach
    void setUp() {
        ratingService = new RatingService(movieRepository, ratingRepository);
    }

    @Test
    void addRating_shouldThrowMovieNotFoundException_whenMovieDoesNotExist() {
        // Given
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(999L);
        request.setUserName("Ray");
        request.setStars(5);
        request.setComment("Great!");

        when(movieRepository.existsById(999L)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> ratingService.addRating(request))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Movie with id 999 not found");

        verify(movieRepository).existsById(999L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void addRating_shouldSaveRatingAndReturnResponse_whenValidRequest() {
        // Given
        Long movieId = 1L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        request.setUserName("Ray");
        request.setStars(4);
        request.setComment("Nice movie!");

        Movie movie = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        movie.setId(movieId);

        Rating savedRating = new Rating();
        savedRating.setId(100L);
        savedRating.setMovie(movie);
        savedRating.setUserName("Ray");
        savedRating.setStars(4);
        savedRating.setComment("Nice movie!");
        savedRating.setCreatedAt(LocalDateTime.of(2025, 12, 8, 10, 0));

        when(movieRepository.existsById(movieId)).thenReturn(true);
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        // When
        RatingResponse response = ratingService.addRating(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getUserName()).isEqualTo("Ray");
        assertThat(response.getStars()).isEqualTo(4);
        assertThat(response.getComment()).isEqualTo("Nice movie!");
        assertThat(response.getCreatedAt()).isEqualTo(LocalDateTime.of(2025, 12, 8, 10, 0));

        verify(movieRepository).existsById(movieId);
        verify(movieRepository).findById(movieId);
        verify(ratingRepository).save(any(Rating.class));
    }

    @Test
    void getRatingsByMovieId_shouldThrowMovieNotFoundException_whenMovieDoesNotExist() {
        // Given
        Long movieId = 999L;
        when(movieRepository.existsById(movieId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> ratingService.getRatingsByMovieId(movieId))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Movie with id 999 not found");

        verify(movieRepository).existsById(movieId);
        verify(ratingRepository, never()).findByMovieId(any());
    }

    @Test
    void getRatingsByMovieId_shouldReturnListOfResponses_whenRatingsExist() {
        // Given
        Long movieId = 1L;
        when(movieRepository.existsById(movieId)).thenReturn(true);

        Rating r1 = new Rating();
        r1.setId(1L);
        r1.setUserName("Alice");
        r1.setStars(5);
        r1.setComment("Perfect!");
        r1.setCreatedAt(LocalDateTime.now());

        Rating r2 = new Rating();
        r2.setId(2L);
        r2.setUserName("Bob");
        r2.setStars(3);
        r2.setComment("Okay");
        r2.setCreatedAt(LocalDateTime.now());

        when(ratingRepository.findByMovieId(movieId)).thenReturn(Arrays.asList(r1, r2));

        // When
        List<RatingResponse> responses = ratingService.getRatingsByMovieId(movieId);

        // Then
        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getUserName()).isEqualTo("Alice");
        assertThat(responses.get(1).getStars()).isEqualTo(3);

        verify(movieRepository).existsById(movieId);
        verify(ratingRepository).findByMovieId(movieId);
    }
}