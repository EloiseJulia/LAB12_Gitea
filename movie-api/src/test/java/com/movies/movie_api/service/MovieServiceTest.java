package com.movies.movie_api.service;

import com.movies.movie_api.dto.MovieResponse;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import org.junit.jupiter.api.DisplayName;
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

    
    @InjectMocks
    private MovieService movieService;

    
    @Test
    @DisplayName("Should return all movies properly mapped to DTOs")
    void shouldReturnAllMovies() {
        
        Movie movie1 = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        Movie movie2 = new Movie("Titanic", "Cameron", 1997, "Romance");
        
        when(movieRepository.findAll()).thenReturn(Arrays.asList(movie1, movie2));
        List<MovieResponse> result = movieService.getAllMovies();

        
        assertEquals(2, result.size(), "Should return 2 movies");
        assertEquals("Inception", result.get(0).getTitle());
        assertEquals("Titanic", result.get(1).getTitle());
        
        
        verify(movieRepository, times(1)).findAll();
    }

    
    @Test
    @DisplayName("Should return movie details when ID exists")
    void shouldReturnMovieById() {
        
        Long movieId = 1L;
        Movie movie = new Movie("The Godfather", "Coppola", 1972, "Crime");
        movie.setId(movieId);
        
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        
        MovieResponse result = movieService.getMovieById(movieId);

        
        assertNotNull(result);
        assertEquals("The Godfather", result.getTitle());
        assertEquals(1972, result.getReleaseYear());
    }

    
    @Test
    @DisplayName("Should throw MovieNotFoundException when ID does not exist")
    void shouldThrowExceptionWhenMovieNotFound() {
        Long invalidId = 999L;
        when(movieRepository.findById(invalidId)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(invalidId);
        }, "Should throw exception if movie not found");
    }

    @Test
    @DisplayName("Should calculate average rating correctly")
    void shouldCalculateAverageRating() {
        Long movieId = 1L;
        Movie movie = new Movie("Matrix", "Wachowskis", 1999, "Sci-Fi");
        Rating r1 = new Rating(movie, "User1", 5, "Good");
        Rating r2 = new Rating(movie, "User2", 3, "Okay");
        movie.setRatings(Arrays.asList(r1, r2));

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));
        Double average = movieService.getAverageRating(movieId);
        assertEquals(4.0, average, 0.01, "Average should be 4.0");
    }
}