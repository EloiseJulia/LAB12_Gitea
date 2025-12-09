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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void getAllMovies_ShouldReturnListOfMovies() {
        Movie movie1 = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie1.setId(1L);
        Movie movie2 = new Movie("The Matrix", "Wachowskis", 1999, "Sci-Fi");
        movie2.setId(2L);
        when(movieRepository.findAll()).thenReturn(Arrays.asList(movie1, movie2));
        when(ratingRepository.findByMovieId(anyLong())).thenReturn(Collections.emptyList());

        List<MovieResponse> movies = movieService.getAllMovies();

        assertEquals(2, movies.size());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    void getMovieById_WhenExists_ShouldReturnMovie() {
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie.setId(1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());

        MovieResponse result = movieService.getMovieById(1L);

        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
    }

    @Test
    void getMovieById_WhenNotExists_ShouldThrowException() {
        when(movieRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(1L));
    }

    @Test
    void getAverageRating_ShouldReturnCorrectAverage() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        Rating r1 = new Rating(5, "Great", "User1");
        Rating r2 = new Rating(3, "Okay", "User2");
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(r1, r2));

        Double average = movieService.getAverageRating(1L);

        assertEquals(4.0, average);
    }

    @Test
    void createMovie_ShouldReturnSavedMovie() {
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);

        Movie savedMovie = movieService.createMovie(movie);

        assertNotNull(savedMovie);
        assertEquals("Inception", savedMovie.getTitle());
    }
}
