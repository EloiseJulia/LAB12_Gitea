package com.movies.movieapi.service;

import com.movies.movieapi.dto.MovieResponse;
import com.movies.movieapi.exception.InvalidRatingException;
import com.movies.movieapi.exception.MovieNotFoundException;
import com.movies.movieapi.model.Movie;
import com.movies.movieapi.model.Rating;
import com.movies.movieapi.repository.MovieRepository;
import com.movies.movieapi.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void getAllMoviesReturnsResponsesWithAverageAndCount() {
        Movie movie1 = new Movie();
        movie1.setId(1L);
        movie1.setTitle("A");
        Movie movie2 = new Movie();
        movie2.setId(2L);
        movie2.setTitle("B");

        Rating rating1 = new Rating();
        rating1.setStars(4);
        Rating rating2 = new Rating();
        rating2.setStars(5);

        when(movieRepository.findAll()).thenReturn(List.of(movie1, movie2));
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of(rating1, rating2));
        when(ratingRepository.findByMovieId(2L)).thenReturn(List.of());

        List<MovieResponse> responses = movieService.getAllMovies();

        assertEquals(2, responses.size());
        MovieResponse first = responses.get(0);
        assertEquals(2, first.getTotalRatings());
        assertEquals(4.5, first.getAverageRating());
        MovieResponse second = responses.get(1);
        assertEquals(0, second.getTotalRatings());
        assertNull(second.getAverageRating());
    }

    @Test
    void getMovieByIdThrowsForNullId() {
        assertThrows(InvalidRatingException.class, () -> movieService.getMovieById(null));
    }

    @Test
    void getAverageRatingReturnsNullWhenNoRatings() {
        Movie movie = new Movie();
        movie.setId(10L);
        when(movieRepository.findById(10L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(10L)).thenReturn(List.of());

        Double average = movieService.getAverageRating(10L);

        assertNull(average);
    }

    @Test
    void getMovieByIdThrowsWhenNotFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(99L));
    }
}
