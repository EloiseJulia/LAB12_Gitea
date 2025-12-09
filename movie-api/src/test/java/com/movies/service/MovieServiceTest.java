package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovieService Unit Tests")
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie testMovie;
    private Movie testMovieWithRatings;

    @BeforeEach
    void setUp() {
        testMovie = new Movie("Test Movie", "Test Director", 2024, "Action");
        testMovie.setId(1L);
        testMovie.setRatings(new ArrayList<>());

        testMovieWithRatings = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovieWithRatings.setId(2L);
        
        List<Rating> ratings = new ArrayList<>();
        Rating rating1 = new Rating(testMovieWithRatings, "John", 5, "Amazing!", LocalDateTime.now());
        rating1.setId(1L);
        Rating rating2 = new Rating(testMovieWithRatings, "Jane", 4, "Great movie", LocalDateTime.now());
        rating2.setId(2L);
        Rating rating3 = new Rating(testMovieWithRatings, "Bob", 5, "Masterpiece", LocalDateTime.now());
        rating3.setId(3L);
        
        ratings.add(rating1);
        ratings.add(rating2);
        ratings.add(rating3);
        testMovieWithRatings.setRatings(ratings);
    }

    @Test
    @DisplayName("Should return all movies when movies exist")
    void testGetAllMovies_Success() {
        List<Movie> movies = Arrays.asList(testMovie, testMovieWithRatings);
        when(movieRepository.findAll()).thenReturn(movies);

        List<MovieResponse> result = movieService.getAllMovies();

        assertNotNull(result);
        assertEquals(2, result.size());
        
        MovieResponse firstMovie = result.get(0);
        assertEquals("Test Movie", firstMovie.getTitle());
        assertEquals("Test Director", firstMovie.getDirector());
        assertNull(firstMovie.getAverageRating());
        assertEquals(0, firstMovie.getTotalRatings());
        
        MovieResponse secondMovie = result.get(1);
        assertEquals("Inception", secondMovie.getTitle());
        assertEquals(4.666666666666667, secondMovie.getAverageRating(), 0.01); // Average of 5, 4, 5
        assertEquals(3, secondMovie.getTotalRatings());
        
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return movie when ID exists")
    void testGetMovieById_Success() {
        when(movieRepository.findById(2L)).thenReturn(Optional.of(testMovieWithRatings));

        MovieResponse result = movieService.getMovieById(2L);

        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Inception", result.getTitle());
        assertEquals("Christopher Nolan", result.getDirector());
        assertEquals(2010, result.getReleaseYear());
        assertEquals("Sci-Fi", result.getGenre());
        assertEquals(3, result.getTotalRatings());
        assertNotNull(result.getAverageRating());
        assertEquals(4.666666666666667, result.getAverageRating(), 0.01);
        
        verify(movieRepository, times(1)).findById(2L);
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when movie ID does not exist")
    void testGetMovieById_NotFound() {
        Long nonExistentId = 999L;
        when(movieRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        MovieNotFoundException exception = assertThrows(
            MovieNotFoundException.class,
            () -> movieService.getMovieById(nonExistentId)
        );
        
        assertEquals("Movie with id 999 not found", exception.getMessage());
        verify(movieRepository, times(1)).findById(nonExistentId);
    }

    @Test
    @DisplayName("Should calculate correct average rating when movie has ratings")
    void testGetAverageRating_WithRatings() {
        when(movieRepository.findById(2L)).thenReturn(Optional.of(testMovieWithRatings));

        Double averageRating = movieService.getAverageRating(2L);

        assertNotNull(averageRating);
        assertEquals(4.666666666666667, averageRating, 0.01); // (5 + 4 + 5) / 3
        verify(movieRepository, times(1)).findById(2L);
    }

    @Test
    @DisplayName("Should return null when movie has no ratings")
    void testGetAverageRating_NoRatings() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        Double averageRating = movieService.getAverageRating(1L);

        assertNull(averageRating, "Average rating should be null when movie has no ratings");
        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when calculating average for non-existent movie")
    void testGetAverageRating_MovieNotFound() {
        Long nonExistentId = 999L;
        when(movieRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        MovieNotFoundException exception = assertThrows(
            MovieNotFoundException.class,
            () -> movieService.getAverageRating(nonExistentId)
        );
        
        assertEquals("Movie with id 999 not found", exception.getMessage());
        verify(movieRepository, times(1)).findById(nonExistentId);
    }

    @Test
    @DisplayName("Should return empty list when no movies exist")
    void testGetAllMovies_EmptyList() {
        // Arrange
        when(movieRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(movieRepository, times(1)).findAll();
    }
}