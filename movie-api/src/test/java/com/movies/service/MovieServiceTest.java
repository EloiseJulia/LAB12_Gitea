package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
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

    @BeforeEach
    void setUp() {
        testMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovie.setId(1L);
    }

    @Test
    @DisplayName("getAllMovies should return empty list when no movies exist")
    void getAllMovies_ReturnsEmptyList_WhenNoMovies() {
        // Arrange
        when(movieRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getAllMovies should return movie list when movies exist")
    void getAllMovies_ReturnsMovieList_WhenMoviesExist() {
        // Arrange
        Movie movie2 = new Movie("The Dark Knight", "Christopher Nolan", 2008, "Action");
        movie2.setId(2L);
        when(movieRepository.findAll()).thenReturn(Arrays.asList(testMovie, movie2));

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        assertEquals("The Dark Knight", result.get(1).getTitle());
    }

    @Test
    @DisplayName("getMovieById should return movie when movie exists")
    void getMovieById_ReturnsMovie_WhenMovieExists() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act
        MovieResponse result = movieService.getMovieById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
        assertEquals("Christopher Nolan", result.getDirector());
    }

    @Test
    @DisplayName("getMovieById should throw MovieNotFoundException when movie does not exist")
    void getMovieById_ThrowsException_WhenMovieNotFound() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(999L));
    }

    @Test
    @DisplayName("getAverageRating should return correct average when ratings exist")
    void getAverageRating_ReturnsCorrectAverage() {
        // Arrange
        Rating rating1 = new Rating(testMovie, "User1", 4, "Good");
        Rating rating2 = new Rating(testMovie, "User2", 5, "Excellent");
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));

        // Act
        Double result = movieService.getAverageRating(1L);

        // Assert
        assertNotNull(result);
        assertEquals(4.5, result);
    }

    @Test
    @DisplayName("getAverageRating should return null when no ratings exist")
    void getAverageRating_ReturnsNull_WhenNoRatings() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());

        // Act
        Double result = movieService.getAverageRating(1L);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("getAverageRating should throw MovieNotFoundException when movie does not exist")
    void getAverageRating_ThrowsException_WhenMovieNotFound() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> movieService.getAverageRating(999L));
    }
}
