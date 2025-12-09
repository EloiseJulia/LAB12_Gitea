package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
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

    private Movie testMovie;
    private Rating testRating1;
    private Rating testRating2;

    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Inception");
        testMovie.setDirector("Christopher Nolan");
        testMovie.setReleaseYear(2010);
        testMovie.setGenre("Sci-Fi");

        testRating1 = new Rating();
        testRating1.setId(1L);
        testRating1.setMovie(testMovie);
        testRating1.setUserName("John");
        testRating1.setStars(5);
        testRating1.setComment("Amazing movie!");
        testRating1.setCreatedAt(LocalDateTime.now());

        testRating2 = new Rating();
        testRating2.setId(2L);
        testRating2.setMovie(testMovie);
        testRating2.setUserName("Jane");
        testRating2.setStars(4);
        testRating2.setComment("Good, but complex");
        testRating2.setCreatedAt(LocalDateTime.now().minusDays(1));

        testMovie.setRatings(Arrays.asList(testRating1, testRating2));
    }

    @Test
    void getAllMovies_ShouldReturnAllMovies() {
        // Arrange
        Movie movie2 = new Movie();
        movie2.setId(2L);
        movie2.setTitle("The Matrix");

        when(movieRepository.findAll()).thenReturn(Arrays.asList(testMovie, movie2));

        // Act
        var result = movieService.getAllMovies();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());

        // 验证第一个电影
        MovieResponse firstMovie = result.get(0);
        assertEquals("Inception", firstMovie.getTitle());
        assertEquals(4.5, firstMovie.getAverageRating());
        assertEquals(2, firstMovie.getTotalRatings());

        verify(movieRepository, times(1)).findAll();
    }

    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act
        var result = movieService.getMovieById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
        assertEquals(4.5, result.getAverageRating());
        assertEquals(2, result.getTotalRatings());
        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    void getMovieById_WithInvalidId_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(999L);
        });
        verify(movieRepository, times(1)).findById(999L);
    }

    @Test
    void getAverageRating_WithRatings_ShouldCalculateCorrectly() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(testRating1, testRating2));

        // Act
        Double average = movieService.getAverageRating(1L);

        // Assert
        assertNotNull(average);
        assertEquals(4.5, average);
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    void getAverageRating_WithNoRatings_ShouldReturnNull() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of());

        // Act
        Double average = movieService.getAverageRating(1L);

        // Assert
        assertNull(average);
    }

    @Test
    void getAverageRating_WithNonExistentMovie_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getAverageRating(999L);
        });
    }
}