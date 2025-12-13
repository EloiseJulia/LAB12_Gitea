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
    private Rating testRating;
    
    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Test Movie");
        testMovie.setDirector("Test Director");
        testMovie.setReleaseYear(2023);
        testMovie.setGenre("Test Genre");
        
        testRating = new Rating();
        testRating.setId(1L);
        testRating.setStars(5);
        testRating.setUserName("Test User");
        testRating.setComment("Great movie!");
        testRating.setCreatedAt(LocalDateTime.now());
        testRating.setMovie(testMovie);
        
        testMovie.getRatings().add(testRating);
    }
    
    @Test
    void getAllMovies_ShouldReturnAllMovies() {
        // Arrange
        Movie movie2 = new Movie("Movie 2", "Director 2", 2022, "Action");
        movie2.setId(2L);
        
        when(movieRepository.findAll()).thenReturn(List.of(testMovie, movie2));
        
        // Act
        List<MovieResponse> movies = movieService.getAllMovies();
        
        // Assert
        assertEquals(2, movies.size());
        verify(movieRepository, times(1)).findAll();
    }
    
    @Test
    void getMovieById_ShouldReturnMovie_WhenIdExists() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        
        // Act
        MovieResponse result = movieService.getMovieById(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals("Test Movie", result.getTitle());
        assertEquals(5.0, result.getAverageRating());
        assertEquals(1, result.getTotalRatings());
    }
    
    @Test
    void getMovieById_ShouldThrowException_WhenIdDoesNotExist() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(99L);
        });
    }
    
    @Test
    void getAverageRating_ShouldReturnAverage_WhenRatingsExist() {
        // Arrange
        Rating rating2 = new Rating();
        rating2.setStars(3);
        testMovie.getRatings().add(rating2);
        
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        
        // Act
        Double average = movieService.getAverageRating(1L);
        
        // Assert
        assertEquals(4.0, average);  // (5+3)/2 = 4
    }
    
    @Test
    void getAverageRating_ShouldReturnNull_WhenNoRatings() {
        // Arrange
        testMovie.getRatings().clear();
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        
        // Act
        Double average = movieService.getAverageRating(1L);
        
        // Assert
        assertNull(average);
    }
}