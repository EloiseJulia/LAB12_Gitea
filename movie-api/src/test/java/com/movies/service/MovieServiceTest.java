package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

class MovieServiceTest {
    private MovieRepository movieRepository;
    private RatingRepository ratingRepository;
    private MovieService movieService;

    @BeforeEach
    void setup() {
        movieRepository = Mockito.mock(MovieRepository.class);
        ratingRepository = Mockito.mock(RatingRepository.class);
        movieService = new MovieService(movieRepository, ratingRepository);
    }

    @Test
    void getAllMovies_returnsList() {
        Movie m = new Movie("Title", "Dir", 2000, "Genre");
        Mockito.when(movieRepository.findAll()).thenReturn(List.of(m));
        Mockito.when(ratingRepository.findByMovieId(Mockito.any())).thenReturn(Collections.emptyList());
        List<MovieResponse> list = movieService.getAllMovies();
        Assertions.assertEquals(1, list.size());
        Assertions.assertEquals("Title", list.get(0).getTitle());
    }

    @Test
    void getMovieById_notFound_throws() {
        Mockito.when(movieRepository.findById(1L)).thenReturn(Optional.empty());
        Assertions.assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(1L));
    }

    @Test
    void getAverageRating_noRatings_returnsNull() {
        Movie m = new Movie("T","D",2000,"G");
        Mockito.when(movieRepository.findById(1L)).thenReturn(Optional.of(m));
        Mockito.when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());
        Assertions.assertNull(movieService.getAverageRating(1L));
    }

    @Test
    void getAverageRating_withRatings_returnsAverage() {
        Movie m = new Movie("T","D",2000,"G");
        Mockito.when(movieRepository.findById(1L)).thenReturn(Optional.of(m));
        Rating r1 = new Rating(m, "u1", 3, "c");
        Rating r2 = new Rating(m, "u2", 5, "c");
        Mockito.when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(r1, r2));
        Double avg = movieService.getAverageRating(1L);
        Assertions.assertEquals(4.0, avg);
    }
}
