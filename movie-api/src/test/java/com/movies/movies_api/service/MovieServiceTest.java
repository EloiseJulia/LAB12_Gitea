package com.movies.movies_api.service;

import com.movies.movies_api.dto.MovieResponse;
import com.movies.movies_api.exception.MovieNotFoundException;
import com.movies.movies_api.model.Movie;
import com.movies.movies_api.model.Rating;
import com.movies.movies_api.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void shouldReturnAllMovies() {
        Movie movie1 = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        Movie movie2 = new Movie("Titanic", "Cameron", 1997, "Romance");
        when(movieRepository.findAll()).thenReturn(Arrays.asList(movie1, movie2));

        List<MovieResponse> result = movieService.getAllMovies();

        assertEquals(2, result.size());
        assertEquals("Inception", result.get(0).getTitle());
    }

    @Test
    void shouldReturnMovieById_WhenExists() {
        Long movieId = 1L;
        Movie movie = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        movie.setId(movieId);
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        MovieResponse result = movieService.getMovieById(movieId);

        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
    }

    @Test
    void shouldThrowException_WhenMovieNotFound() {
        Long nonExistentId = 99L;
        when(movieRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        MovieNotFoundException exception = assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(nonExistentId);
        });

        assertEquals("Movie with id 99 not found", exception.getMessage());
    }

    @Test
    void shouldCalculateAverageRatingCorrectly() {
        Long movieId = 1L;
        Movie movie = new Movie();
        movie.setId(movieId);

        Rating r1 = new Rating(movie, "User1", 5, "Good", null);
        Rating r2 = new Rating(movie, "User2", 3, "Okay", null);
        movie.setRatings(Arrays.asList(r1, r2));

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        Double average = movieService.getAverageRating(movieId);

        assertEquals(4.0, average);
    }
}