package com.movies.movie_api.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.movies.movie_api.dto.MovieResponse;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    public void getAllMovies_ShouldReturnListOfMovies() {

        Movie movie1 = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        Movie movie2 = new Movie("The Matrix", "Wachowskis", 1999, "Sci-Fi");
        when(movieRepository.findAll()).thenReturn(Arrays.asList(movie1, movie2));
        when(ratingRepository.findAverageRatingByMovieId(any())).thenReturn(null);
        when(ratingRepository.countRatingsByMovieId(any())).thenReturn(0);

        List<MovieResponse> result = movieService.getAllMovies();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        assertEquals("The Matrix", result.get(1).getTitle());
    }

    @Test
    public void getMovieById_WithValidId_ShouldReturnMovie() {

        Long movieId = 1L;
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie.setId(movieId);
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        when(ratingRepository.findAverageRatingByMovieId(movieId)).thenReturn(4.5);
        when(ratingRepository.countRatingsByMovieId(movieId)).thenReturn(10);

        MovieResponse result = movieService.getMovieById(movieId);

        assertNotNull(result);
        assertEquals(movieId, result.getId());
        assertEquals("Inception", result.getTitle());
        assertEquals(4.5, result.getAverageRating());
        assertEquals(10, result.getTotalRatings());
    }

    @Test
    public void getMovieById_WithInvalidId_ShouldThrowException() {

        Long movieId = 999L;
        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(movieId);
        });
    }
}