package com.movies.movies.service;

import com.movies.movies.dto.MovieResponse;
import com.movies.movies.exception.MovieNotFoundException;
import com.movies.movies.model.Movie;
import com.movies.movies.model.Rating;
import com.movies.movies.repository.MovieRepository;
import com.movies.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovieService Unit Tests")
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie testMovie;
    private Movie testMovie2;

    @BeforeEach
    void setUp() {
        testMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovie.setId(1L);

        testMovie2 = new Movie("The Matrix", "Wachowski", 1999, "Sci-Fi");
        testMovie2.setId(2L);
    }

    @Test
    @DisplayName("getAllMovies should return list of all movies")
    void getAllMovies_ShouldReturnAllMovies() {
        // Arrange
        List<Movie> movies = Arrays.asList(testMovie, testMovie2);

        when(movieRepository.findAll()).thenReturn(movies);
        // Mock findById for each movie (called by getAverageRating -> findMovieOrThrow)
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(movieRepository.findById(2L)).thenReturn(Optional.of(testMovie2));
        when(ratingRepository.findByMovieId(anyLong())).thenReturn(Collections.emptyList());

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        assertEquals("The Matrix", result.get(1).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getMovieById should return movie when it exists")
    void getMovieById_WhenMovieExists_ShouldReturnMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());

        // Act
        MovieResponse result = movieService.getMovieById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Inception", result.getTitle());
        assertEquals("Christopher Nolan", result.getDirector());
        assertEquals(2010, result.getReleaseYear());
        assertEquals("Sci-Fi", result.getGenre());
    }

    @Test
    @DisplayName("getMovieById should throw exception when movie not found")
    void getMovieById_WhenMovieNotFound_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
                MovieNotFoundException.class,
                () -> movieService.getMovieById(999L));

        assertTrue(exception.getMessage().contains("999"));
    }

    @Test
    @DisplayName("getAverageRating should calculate correct average")
    void getAverageRating_ShouldCalculateCorrectAverage() {
        // Arrange
        Rating rating1 = new Rating(testMovie, "User1", 4, "Good");
        Rating rating2 = new Rating(testMovie, "User2", 5, "Excellent");
        Rating rating3 = new Rating(testMovie, "User3", 3, "Average");
        List<Rating> ratings = Arrays.asList(rating1, rating2, rating3);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        // Act
        Double average = movieService.getAverageRating(1L);

        // Assert
        assertNotNull(average);
        assertEquals(4.0, average, 0.01); // (4 + 5 + 3) / 3 = 4.0
    }

    @Test
    @DisplayName("getAverageRating should return null when no ratings exist")
    void getAverageRating_WhenNoRatings_ShouldReturnNull() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());

        // Act
        Double average = movieService.getAverageRating(1L);

        // Assert
        assertNull(average);
    }

    @Test
    @DisplayName("getAverageRating should throw exception for non-existent movie")
    void getAverageRating_WhenMovieNotFound_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                MovieNotFoundException.class,
                () -> movieService.getAverageRating(999L));
    }
}
