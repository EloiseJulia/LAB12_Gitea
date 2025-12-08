package com.movies.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovieService Unit Tests")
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
    @DisplayName("Should retrieve all movies successfully")
    void testGetAllMovies() {
        // Arrange
        Movie movie1 = new Movie("The Matrix", "Lana Wachowski", 1999, "Sci-Fi");
        movie1.setId(1L);
        Movie movie2 = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie2.setId(2L);
        
        List<Movie> movieList = new ArrayList<>();
        movieList.add(movie1);
        movieList.add(movie2);
        
        when(movieRepository.findAll()).thenReturn(movieList);
        when(ratingRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());
        when(ratingRepository.findByMovieId(2L)).thenReturn(new ArrayList<>());

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("The Matrix", result.get(0).getTitle());
        assertEquals("Inception", result.get(1).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return movie by valid ID")
    void testGetMovieById_Success() {
        // Arrange
        Movie movie = new Movie("The Matrix", "Lana Wachowski", 1999, "Sci-Fi");
        movie.setId(1L);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());

        // Act
        MovieResponse result = movieService.getMovieById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("The Matrix", result.getTitle());
        assertEquals("Lana Wachowski", result.getDirector());
        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException for invalid ID")
    void testGetMovieById_NotFound() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(999L));
        verify(movieRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should calculate average rating correctly")
    void testGetAverageRating_WithRatings() {
        // Arrange
        Movie movie = new Movie("The Matrix", "Lana Wachowski", 1999, "Sci-Fi");
        movie.setId(1L);
        
        Rating rating1 = new Rating(movie, "Alice", 5, "Great movie!", null);
        Rating rating2 = new Rating(movie, "Bob", 4, "Good movie", null);
        Rating rating3 = new Rating(movie, "Charlie", 3, "Average", null);
        
        List<Rating> ratings = new ArrayList<>();
        ratings.add(rating1);
        ratings.add(rating2);
        ratings.add(rating3);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        // Act
        Double averageRating = movieService.getAverageRating(1L);

        // Assert
        assertNotNull(averageRating);
        assertEquals(4.0, averageRating);
        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should return null average rating when no ratings exist")
    void testGetAverageRating_NoRatings() {
        // Arrange
        Movie movie = new Movie("The Matrix", "Lana Wachowski", 1999, "Sci-Fi");
        movie.setId(1L);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());

        // Act
        Double averageRating = movieService.getAverageRating(1L);

        // Assert
        assertNull(averageRating);
        verify(movieRepository, times(1)).findById(1L);
    }
}
