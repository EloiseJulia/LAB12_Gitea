package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;
    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void shouldThrowMovieNotFoundWhenMovieDoesNotExist() {
        given(movieRepository.findById(999L)).willReturn(Optional.empty());
        AddRatingRequest request = new AddRatingRequest(999L, "Alice", 5, "Great");

        assertThatThrownBy(() -> ratingService.addRating(request))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Movie with id 999 not found");
    }

    @Test
    void shouldSaveAndReturnRatingWhenMovieExists() {
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
        given(movieRepository.findById(1L)).willReturn(Optional.of(movie));

        Rating saved = new Rating(movie, "Alice", 5, "Mind-blowing");
        saved.setId(10L);
        saved.setCreatedAt(LocalDateTime.now());
        given(ratingRepository.save(any(Rating.class))).willReturn(saved);

        AddRatingRequest request = new AddRatingRequest(1L, "Alice", 5, "Mind-blowing");
        RatingResponse response = ratingService.addRating(request);

        assertThat(response.getStars()).isEqualTo(5);
        assertThat(response.getUserName()).isEqualTo("Alice");
        then(ratingRepository).should().save(any(Rating.class));
    }

    @Test
    void shouldReturnRatingsListWhenMovieExists() {
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
        given(movieRepository.existsById(1L)).willReturn(true);

        Rating r1 = new Rating(movie, "Alice", 5, "Great");
        r1.setCreatedAt(LocalDateTime.now());
        Rating r2 = new Rating(movie, "Bob", 4, "Good");
        r2.setCreatedAt(LocalDateTime.now());
        given(ratingRepository.findByMovieId(1L)).willReturn(List.of(r1, r2));

        List<RatingResponse> ratings = ratingService.getRatingsByMovieId(1L);

        assertThat(ratings).hasSize(2);
        assertThat(ratings).extracting("stars").containsExactly(5, 4);
    }

    @Test
    void shouldThrowMovieNotFoundWhenFetchingRatingsOfNonExistentMovie() {
        given(movieRepository.existsById(999L)).willReturn(false);

        assertThatThrownBy(() -> ratingService.getRatingsByMovieId(999L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Movie with id 999 not found");
    }
}