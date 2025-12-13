package com.movies;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import com.movies.service.RatingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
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

    private Movie movie;
    private AddRatingRequest request;

    @BeforeEach
    void setUp() {
        movie = new Movie("Amelie", "Jeunet", 2001, "Romance");
        movie.setId(1L);
        request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("Alice");
        request.setStars(5);
        request.setComment("Lovely!");
    }

    @Test
    void addRating_shouldSaveAndReturnResponse() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> {
            Rating r = invocation.getArgument(0);
            r.setId(100L);
            return r;
        });

        RatingResponse response = ratingService.addRating(request);

        assertThat(response.getUserName()).isEqualTo("Alice");
        assertThat(response.getStars()).isEqualTo(5);
        verify(ratingRepository).save(any(Rating.class));
    }

    @Test
    void addRating_shouldThrowIfMovieNotFound() {
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        request.setMovieId(999L);

        assertThatThrownBy(() -> ratingService.addRating(request))
                .isInstanceOf(MovieNotFoundException.class);
    }

    @Test
    void getRatingsByMovieId_shouldReturnEmptyList_whenNoRatings() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList());

        var result = ratingService.getRatingsByMovieId(1L);

        assertThat(result).isEmpty();
    }
}