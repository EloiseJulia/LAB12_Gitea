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
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;
    
    @Mock
    private RatingRepository ratingRepository;
    
    @InjectMocks
    private MovieService movieService;
    
    private Movie movie1;
    private Movie movie2;
    
    @BeforeEach
    void setUp() {
        movie1 = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie1.setId(1L);
        
        movie2 = new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama");
        movie2.setId(2L);
    }
    
    // --- 1. getAllMovies ---
    @Test
    void getAllMovies_shouldReturnAllMovies() {
        // Arrange
        // movieRepository.findAll() returns the list of Movies
        when(movieRepository.findAll()).thenReturn(Arrays.asList(movie1, movie2));
        
        // Mockito will call ratingRepository.findByMovieId for movie1 (ID 1) and movie2 (ID 2).
        // For each movie, findByMovieId is called twice (once in getAverageRating, once in convertToResponse for total count).
        when(ratingRepository.findByMovieId(anyLong())).thenReturn(Arrays.asList());
        
        // Act
        List<MovieResponse> movies = movieService.getAllMovies();
        
        // Assert
        assertEquals(2, movies.size());
        assertEquals("Inception", movies.get(0).getTitle());
        verify(movieRepository, times(1)).findAll();
        
        // 修正点: 2 部电影 * 每部 2 次 findByMovieId 调用 = 4 次
        verify(ratingRepository, times(4)).findByMovieId(anyLong()); 
    }
    
    // --- 2. getMovieById (Success) ---
    @Test
    void getMovieById_shouldReturnMovieWhenExists() {
        // Arrange
        // 1. Mock the movie lookup
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));
        
        // 2. Mock the rating lookup (called by convertToResponse -> getAverageRating AND convertToResponse for total count)
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());
        
        // Act
        MovieResponse foundMovie = movieService.getMovieById(1L);
        
        // Assert
        assertNotNull(foundMovie);
        assertEquals("Inception", foundMovie.getTitle());
        verify(movieRepository, times(1)).findById(1L);
        // findByMovieId is called twice
        verify(ratingRepository, times(2)).findByMovieId(1L);
    }
    
    // --- 3. getMovieById (Not Found) ---
    @Test
    void getMovieById_shouldThrowExceptionWhenNotFound() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(999L);
        });
        verify(movieRepository, times(1)).findById(999L);
    }
    
    // --- 4. getAverageRating ---
    @Test
    void getAverageRating_shouldReturnCorrectAverage() {
        // Arrange
        Rating rating1 = new Rating();
        rating1.setStars(5);
        
        Rating rating2 = new Rating();
        rating2.setStars(3);
        
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));
        
        // Act
        Double average = movieService.getAverageRating(1L);
        
        // Assert
        assertNotNull(average);
        assertEquals(4.0, average); // (5 + 3) / 2 = 4
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }
    
    @Test
    void getAverageRating_shouldReturnNullWhenNoRatings() {
        // Arrange
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.emptyList());
        
        // Act
        Double average = movieService.getAverageRating(1L);
        
        // Assert
        assertNull(average);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }
    
    // --- 5. searchMovies (Uses the combined repository method) ---
    @Test
    void searchMovies_shouldReturnMatchingMovies() {
        // Arrange
        String keyword = "God";
        
        // 1. Mock the combined search method (findByTitleContainingIgnoreCaseOr...)
        when(movieRepository.findByTitleContainingIgnoreCaseOrDirectorContainingIgnoreCaseOrGenreContainingIgnoreCase(
                keyword, keyword, keyword)).thenReturn(Arrays.asList(movie2));
        
        // 2. Mock the rating lookup for the returned movie (called twice for the single movie2)
        when(ratingRepository.findByMovieId(2L)).thenReturn(Collections.emptyList());
        
        // Act
        List<MovieResponse> results = movieService.searchMovies(keyword);
        
        // Assert
        assertEquals(1, results.size());
        assertEquals("The Godfather", results.get(0).getTitle());
        
        // Verify the correct combined repository method was called
        verify(movieRepository, times(1)).findByTitleContainingIgnoreCaseOrDirectorContainingIgnoreCaseOrGenreContainingIgnoreCase(
                keyword, keyword, keyword);
        // Verify rating lookup for the one returned movie (2L)
        verify(ratingRepository, times(2)).findByMovieId(2L);
    }
    
    @Test
    void searchMovies_shouldReturnEmptyListWhenKeywordIsBlank() {
        // Act
        List<MovieResponse> results = movieService.searchMovies(" ");
        
        // Assert
        assertTrue(results.isEmpty());
        // Verify no repository methods were called for blank keyword
        verify(movieRepository, never()).findByTitleContainingIgnoreCaseOrDirectorContainingIgnoreCaseOrGenreContainingIgnoreCase(
                anyString(), anyString(), anyString());
    }
}