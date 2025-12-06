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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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
    private List<Rating> testRatings;

    @BeforeEach
    void setUp() {
        testMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovie.setId(1L);

        testRatings = new ArrayList<>();
        Rating rating1 = new Rating();
        rating1.setStars(5);
        Rating rating2 = new Rating();
        rating2.setStars(4);
        testRatings.add(rating1);
        testRatings.add(rating2);
        testMovie.setRatings(testRatings);
    }

    @Test
    void testGetAllMovies_ReturnsEmptyList_WhenNoMoviesExist() {
        // Arrange
        when(movieRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(movieRepository).findAll();
    }

    @Test
    void testGetAllMovies_ReturnsAllMovies_WhenMoviesExist() {
        // Arrange
        List<Movie> movies = new ArrayList<>();
        movies.add(testMovie);
        Movie movie2 = new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama");
        movie2.setId(2L);
        movies.add(movie2);

        when(movieRepository.findAll()).thenReturn(movies);

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        assertEquals("The Godfather", result.get(1).getTitle());
        verify(movieRepository).findAll();
    }

    @Test
    void testGetMovieById_ReturnsMovie_WhenMovieExists() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act
        MovieResponse result = movieService.getMovieById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Inception", result.getTitle());
        assertEquals("Christopher Nolan", result.getDirector());
        assertEquals(2010, result.getReleaseYear());
        assertEquals("Sci-Fi", result.getGenre());
        verify(movieRepository).findById(1L);
    }

    @Test
    void testGetMovieById_ThrowsException_WhenMovieNotFound() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(999L));
        verify(movieRepository).findById(999L);
    }

    @Test
    void testGetAverageRating_ReturnsNull_WhenNoRatingsExist() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());

        // Act
        Double result = movieService.getAverageRating(1L);

        // Assert
        assertNull(result);
        verify(movieRepository).findById(1L);
        verify(ratingRepository).findByMovieId(1L);
    }

    @Test
    void testGetAverageRating_CalculatesCorrectly_WhenRatingsExist() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(testRatings);

        // Act
        Double result = movieService.getAverageRating(1L);

        // Assert
        assertNotNull(result);
        assertEquals(4.5, result, 0.01);
        verify(movieRepository).findById(1L);
        verify(ratingRepository).findByMovieId(1L);
    }

    @Test
    void testConvertToResponse_IncludesAverageRating_WhenRatingsExist() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act
        MovieResponse result = movieService.getMovieById(1L);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getAverageRating());
        assertEquals(4.5, result.getAverageRating(), 0.01);
        assertEquals(2, result.getTotalRatings());
    }

    @Test
    void testConvertToResponse_ReturnsNullAverage_WhenNoRatingsExist() {
        // Arrange
        Movie movieWithoutRatings = new Movie("New Movie", "Director", 2024, "Action");
        movieWithoutRatings.setId(2L);
        movieWithoutRatings.setRatings(new ArrayList<>());
        when(movieRepository.findById(2L)).thenReturn(Optional.of(movieWithoutRatings));

        // Act
        MovieResponse result = movieService.getMovieById(2L);

        // Assert
        assertNotNull(result);
        assertNull(result.getAverageRating());
        assertEquals(0, result.getTotalRatings());
    }
}

