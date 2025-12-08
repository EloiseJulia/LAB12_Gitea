package com.movies.demo.service;

import com.movies.demo.exception.MovieNotFoundException;
import com.movies.demo.model.Rating;
import com.movies.demo.repository.MovieRepository;
import com.movies.demo.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    private MovieService movieService;

    @BeforeEach
    void setUp() {
        movieService = new MovieService(movieRepository, ratingRepository);
    }

    @Test
    void getAverageRating_shouldReturnNull_whenNoRatings() {
        Long movieId = 1L;
        when(movieRepository.existsById(movieId)).thenReturn(true);
        when(ratingRepository.findByMovieId(movieId)).thenReturn(List.of());

        Double result = movieService.getAverageRating(movieId);

        assertThat(result).isNull();
        verify(movieRepository).existsById(movieId);
        verify(ratingRepository).findByMovieId(movieId);
    }

    @Test
    void getAverageRating_shouldThrowException_whenMovieNotFound() {
        Long movieId = 999L;
        when(movieRepository.existsById(movieId)).thenReturn(false);

        assertThatThrownBy(() -> movieService.getAverageRating(movieId))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessage("Movie with id 999 not found");
    }

    @Test
    void getAverageRating_shouldCalculateCorrectly() {
        Long movieId = 1L;
        when(movieRepository.existsById(movieId)).thenReturn(true);
        Rating r1 = new Rating();
        r1.setStars(5);
        Rating r2 = new Rating();
        r2.setStars(3);
        when(ratingRepository.findByMovieId(movieId)).thenReturn(Arrays.asList(r1, r2));

        Double avg = movieService.getAverageRating(movieId);

        assertThat(avg).isEqualTo(4.0);
    }
}