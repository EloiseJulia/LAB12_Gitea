package com.movies.service;

import com.movies.dto.MovieResponse;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    MovieRepository movieRepository;

    @Mock
    RatingRepository ratingRepository;

    @InjectMocks
    MovieService movieService;

    @Test
    void getAllMovies_returnsConvertedResponses() {
        Movie m = new Movie("Title","Dir",2000,"Drama");
        m.setId(1L);

        when(movieRepository.findAll()).thenReturn(List.of(m));
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of());

        java.util.List<MovieResponse> res = movieService.getAllMovies();
        assertThat(res).hasSize(1);
        assertThat(res.get(0).getTitle()).isEqualTo("Title");
        assertThat(res.get(0).getAverageRating()).isNull();
        assertThat(res.get(0).getTotalRatings()).isEqualTo(0);
    }

    @Test
    void getMovieById_notFound_throws() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(99L));
    }

    @Test
    void getAverageRating_withRatings_returnsAverage() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        Rating r1 = new Rating(); r1.setStars(4); r1.setCreatedAt(LocalDateTime.now());
        Rating r2 = new Rating(); r2.setStars(5); r2.setCreatedAt(LocalDateTime.now());
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of(r1, r2));

        Double avg = movieService.getAverageRating(1L);
        assertThat(avg).isEqualTo(4.5);
    }
}
