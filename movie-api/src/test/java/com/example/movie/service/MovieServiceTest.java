package com.example.movie.service;

import com.example.movie.dto.MovieResponse;
import com.example.movie.exception.MovieNotFoundException;
import com.example.movie.model.Movie;
import com.example.movie.model.Rating;
import com.example.movie.repository.MovieRepository;
import com.example.movie.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllMovies_shouldReturnAllMovies() {
        // Arrange
        List<Movie> movies = Arrays.asList(
            new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance"),
            new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi")
        );
        when(movieRepository.findAll()).thenReturn(movies);
        when(ratingRepository.findByMovieId(anyLong())).thenReturn(new ArrayList<>());

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Amelie", result.get(0).getTitle());
        assertEquals("Inception", result.get(1).getTitle());
        verify(movieRepository).findAll();
    }

    @Test
    void getMovieById_shouldReturnMovieWhenExists() {
        // Arrange
        Movie movie = new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance");
        movie.setId(1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());

        // Act
        MovieResponse result = movieService.getMovieById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Amelie", result.getTitle());
        assertEquals("Jean-Pierre Jeunet", result.getDirector());
        verify(movieRepository).findById(1L);
    }

    @Test
    void getMovieById_shouldThrowExceptionWhenNotExists() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(1L));
        verify(movieRepository).findById(1L);
    }

    @Test
    void getAverageRating_shouldReturnAverageWhenRatingsExist() {
        // Arrange
        Movie movie = new Movie("Amelie", "Jean-Pierre Jeunet", 2001, "Romance");
        movie.setId(1L);
        when(movieRepository.existsById(1L)).thenReturn(true);
        
        List<Rating> ratings = Arrays.asList(
            new Rating(movie, "User1", 4, "Good"),
            new Rating(movie, "User2", 5, "Excellent")
        );
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        // Act
        Double average = movieService.getAverageRating(1L);

        // Assert
        assertEquals(4.5, average);
        verify(movieRepository).existsById(1L);
        verify(ratingRepository).findByMovieId(1L);
    }

    @Test
    void getAverageRating_shouldReturnNullWhenNoRatings() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());

        // Act
        Double average = movieService.getAverageRating(1L);

        // Assert
        assertNull(average);
        verify(movieRepository).existsById(1L);
        verify(ratingRepository).findByMovieId(1L);
    }
}