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

import java.util.Arrays;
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

    private Movie movie1;
    private Movie movie2;
    private Rating rating1;
    private Rating rating2;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        movie1 = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie1.setId(1L);
        
        movie2 = new Movie("The Shawshank Redemption", "Frank Darabont", 1994, "Drama");
        movie2.setId(2L);
        
        rating1 = new Rating();
        rating1.setId(1L);
        rating1.setUserName("Alice");
        rating1.setStars(5);
        rating1.setMovie(movie1);
        
        rating2 = new Rating();
        rating2.setId(2L);
        rating2.setUserName("Bob");
        rating2.setStars(3);
        rating2.setMovie(movie1);
    }

    @Test
    void getAllMovies_ShouldReturnAllMovies() {
        // Arrange
        when(movieRepository.findAll()).thenReturn(Arrays.asList(movie1, movie2));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));
        when(ratingRepository.findByMovieId(2L)).thenReturn(List.of());

        // Act
        List<MovieResponse> movies = movieService.getAllMovies();

        // Assert
        assertNotNull(movies);
        assertEquals(2, movies.size());
        
        MovieResponse response1 = movies.get(0);
        assertEquals("Inception", response1.getTitle());
        assertEquals("Christopher Nolan", response1.getDirector());
        assertEquals(2010, response1.getReleaseYear());
        assertEquals(4.0, response1.getAverageRating()); // (5+3)/2 = 4.0
        assertEquals(2, response1.getTotalRatings());
        
        MovieResponse response2 = movies.get(1);
        assertNull(response2.getAverageRating()); // 没有评分
        assertEquals(0, response2.getTotalRatings());
        
        verify(movieRepository, times(1)).findAll();
        verify(ratingRepository, times(1)).findByMovieId(1L);
        verify(ratingRepository, times(1)).findByMovieId(2L);
    }

    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));

        // Act
        MovieResponse response = movieService.getMovieById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Inception", response.getTitle());
        assertEquals(4.0, response.getAverageRating());
        assertEquals(2, response.getTotalRatings());
        
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    void getMovieById_WithInvalidId_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
            MovieNotFoundException.class,
            () -> movieService.getMovieById(99L)
        );
        
        assertEquals("Movie with id 99 not found", exception.getMessage());
        verify(movieRepository, times(1)).findById(99L);
        verify(ratingRepository, never()).findByMovieId(any());
    }

    @Test
    void getAverageRating_WithRatings_ShouldReturnAverage() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));

        // Act
        Double average = movieService.getAverageRating(1L);

        // Assert
        assertNotNull(average);
        assertEquals(4.0, average); // (5+3)/2 = 4.0
        
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    void getAverageRating_WithoutRatings_ShouldReturnNull() {
        // Arrange
        when(movieRepository.existsById(2L)).thenReturn(true);
        when(ratingRepository.findByMovieId(2L)).thenReturn(List.of());

        // Act
        Double average = movieService.getAverageRating(2L);

        // Assert
        assertNull(average);
        
        verify(movieRepository, times(1)).existsById(2L);
        verify(ratingRepository, times(1)).findByMovieId(2L);
    }

    @Test
    void getAverageRating_WithInvalidMovieId_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(99L)).thenReturn(false);

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
            MovieNotFoundException.class,
            () -> movieService.getAverageRating(99L)
        );
        
        assertEquals("Movie with id 99 not found", exception.getMessage());
        verify(movieRepository, times(1)).existsById(99L);
        verify(ratingRepository, never()).findByMovieId(any());
    }
}