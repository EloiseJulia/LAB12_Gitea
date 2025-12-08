package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
    
    private Movie testMovie1;
    private Movie testMovie2;
    
    @BeforeEach
    void setUp() {
        testMovie1 = new Movie();
        testMovie1.setId(1L);
        testMovie1.setTitle("Test Movie 1");
        testMovie1.setDirector("Director 1");
        testMovie1.setReleaseYear(2020);
        testMovie1.setGenre("Action");
        testMovie1.setCreatedAt(LocalDateTime.now());
        testMovie1.setUpdatedAt(LocalDateTime.now());
        
        testMovie2 = new Movie();
        testMovie2.setId(2L);
        testMovie2.setTitle("Test Movie 2");
        testMovie2.setDirector("Director 2");
        testMovie2.setReleaseYear(2021);
        testMovie2.setGenre("Drama");
        testMovie2.setCreatedAt(LocalDateTime.now());
        testMovie2.setUpdatedAt(LocalDateTime.now());
    }
    
    @Test
    @DisplayName("Should return all movies when getAllMovies is called")
    void getAllMovies_ShouldReturnAllMovies() {
        // Arrange
        List<Movie> movies = Arrays.asList(testMovie1, testMovie2);
        when(movieRepository.findAll()).thenReturn(movies);
        
        // Act
        List<MovieResponse> result = movieService.getAllMovies();
        
        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTitle()).isEqualTo("Test Movie 1");
        assertThat(result.get(1).getTitle()).isEqualTo("Test Movie 2");
        verify(movieRepository, times(1)).findAll();
    }
    
    @Test
    @DisplayName("Should return movie when getMovieById is called with valid ID")
    void getMovieById_WithValidId_ShouldReturnMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie1));
        
        // Act
        MovieResponse result = movieService.getMovieById(1L);
        
        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test Movie 1");
        assertThat(result.getDirector()).isEqualTo("Director 1");
        verify(movieRepository, times(1)).findById(1L);
    }
    
    @Test
    @DisplayName("Should throw MovieNotFoundException when getMovieById is called with invalid ID")
    void getMovieById_WithInvalidId_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThatThrownBy(() -> movieService.getMovieById(999L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("Movie with id 999 not found");
        verify(movieRepository, times(1)).findById(999L);
    }
    
    @Test
    @DisplayName("Should return average rating when getAverageRating is called")
    void getAverageRating_ShouldReturnAverage() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findAverageRatingByMovieId(1L)).thenReturn(4.5);
        
        // Act
        Double result = movieService.getAverageRating(1L);
        
        // Assert
        assertThat(result).isEqualTo(4.5);
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findAverageRatingByMovieId(1L);
    }
    
    @Test
    @DisplayName("Should return movies by genre when getMoviesByGenre is called")
    void getMoviesByGenre_ShouldReturnFilteredMovies() {
        // Arrange
        List<Movie> actionMovies = Arrays.asList(testMovie1);
        when(movieRepository.findByGenre("Action")).thenReturn(actionMovies);
        
        // Act
        List<MovieResponse> result = movieService.getMoviesByGenre("Action");
        
        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getGenre()).isEqualTo("Action");
        verify(movieRepository, times(1)).findByGenre("Action");
    }
    
    @Test
    @DisplayName("Should return movies by search keyword when searchMovies is called")
    void searchMovies_ShouldReturnMatchingMovies() {
        // Arrange
        List<Movie> searchResults = Arrays.asList(testMovie1);
        when(movieRepository.findByTitleContainingIgnoreCase("Test")).thenReturn(searchResults);
        
        // Act
        List<MovieResponse> result = movieService.searchMovies("Test");
        
        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).contains("Test");
        verify(movieRepository, times(1)).findByTitleContainingIgnoreCase("Test");
    }
}