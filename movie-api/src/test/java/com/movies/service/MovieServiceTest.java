package com.movies.service;

import com.movies.entity.Movie;
import com.movies.exception.MovieNotFoundException;
import com.movies.repository.MovieRepository;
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
    
    @InjectMocks
    private MovieService movieService;
    
    private Movie movie1;
    private Movie movie2;
    
    @BeforeEach
    void setUp() {
        movie1 = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie1.setId(1L);
        
        movie2 = new Movie("The Dark Knight", "Christopher Nolan", 2008, "Action");
        movie2.setId(2L);
    }
    
    @Test
    void getAllMovies_ShouldReturnAllMovies() {
        List<Movie> expectedMovies = Arrays.asList(movie1, movie2);
        when(movieRepository.findAll()).thenReturn(expectedMovies);
        
        List<Movie> actualMovies = movieService.getAllMovies();
        
        assertEquals(2, actualMovies.size());
        assertEquals("Inception", actualMovies.get(0).getTitle());
        verify(movieRepository, times(1)).findAll();
    }
    
    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie1));
        
        Movie foundMovie = movieService.getMovieById(1L);
        
        assertNotNull(foundMovie);
        assertEquals("Inception", foundMovie.getTitle());
        verify(movieRepository, times(1)).findById(1L);
    }
    
    @Test
    void getMovieById_WithInvalidId_ShouldThrowException() {
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(999L);
        });
        verify(movieRepository, times(1)).findById(999L);
    }
    
    @Test
    void createMovie_WithValidData_ShouldReturnCreatedMovie() {
        Movie newMovie = new Movie("Interstellar", "Christopher Nolan", 2014, "Sci-Fi");
        when(movieRepository.findByTitle("Interstellar")).thenReturn(Optional.empty());
        when(movieRepository.save(any(Movie.class))).thenReturn(newMovie);
        
        Movie createdMovie = movieService.createMovie(newMovie);
        
        assertNotNull(createdMovie);
        assertEquals("Interstellar", createdMovie.getTitle());
        verify(movieRepository, times(1)).findByTitle("Interstellar");
        verify(movieRepository, times(1)).save(any(Movie.class));
    }
    
    @Test
    void createMovie_WithEmptyTitle_ShouldThrowException() {
        Movie invalidMovie = new Movie("", "Director", 2023, "Genre");
        
        assertThrows(IllegalArgumentException.class, () -> {
            movieService.createMovie(invalidMovie);
        });
    }
    
    @Test
    void createMovie_WithDuplicateTitle_ShouldThrowException() {
        when(movieRepository.findByTitle("Inception")).thenReturn(Optional.of(movie1));
        
        assertThrows(IllegalArgumentException.class, () -> {
            movieService.createMovie(movie1);
        });
        verify(movieRepository, times(1)).findByTitle("Inception");
    }
}
