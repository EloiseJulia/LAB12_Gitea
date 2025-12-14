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
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void shouldReturnAllMovies() {
        // Arrange
        Movie movie = new Movie();
        movie.setId(1L);
        movie.setTitle("Inception");
        movie.setDirector("Nolan");
        movie.setReleaseYear(2010);
        movie.setGenre("Sci-Fi");
        
        when(movieRepository.findAll()).thenReturn(Collections.singletonList(movie));

        // Act
        List<MovieResponse> results = movieService.getAllMovies();

        // Assert
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("Inception", results.get(0).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    void shouldReturnMovieById() {
        // Arrange
        Long movieId = 1L;
        Movie movie = new Movie();
        movie.setId(movieId);
        movie.setTitle("Interstellar");

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        // Act
        MovieResponse response = movieService.getMovieById(movieId);

        // Assert
        assertNotNull(response);
        assertEquals("Interstellar", response.getTitle());
    }

    @Test
    void shouldThrowExceptionWhenMovieNotFound() {
        // Arrange
        Long nonExistentId = 999L;
        when(movieRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(nonExistentId);
        });
    }

    @Test
    void shouldCalculateAverageRating() {
        // Arrange
        Long movieId = 1L;
        when(movieRepository.existsById(movieId)).thenReturn(true);

        Rating r1 = new Rating(); r1.setStars(4);
        Rating r2 = new Rating(); r2.setStars(5);
        when(ratingRepository.findByMovieId(movieId)).thenReturn(Arrays.asList(r1, r2));

        // Act
        Double avg = movieService.getAverageRating(movieId);

        // Assert
        assertEquals(4.5, avg);
    }
}