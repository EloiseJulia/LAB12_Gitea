package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovieService Unit Tests")
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie testMovie;
    private Movie testMovieWithRatings;

    @BeforeEach
    void setUp() {
        testMovie = new Movie("Test Movie", "Test Director", 2024, "Action");
        testMovie.setId(1L);
        testMovie.setRatings(new ArrayList<>());

        testMovieWithRatings = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovieWithRatings.setId(2L);
        
        List<Rating> ratings = new ArrayList<>();
        ratings.add(new Rating(testMovieWithRatings, "John", 5, "Amazing!", LocalDateTime.now()));
        ratings.add(new Rating(testMovieWithRatings, "Jane", 4, "Great", LocalDateTime.now()));
        ratings.add(new Rating(testMovieWithRatings, "Bob", 5, "Wow", LocalDateTime.now()));
        testMovieWithRatings.setRatings(ratings);
    }


    @Test
    @DisplayName("Should return all movies with correct data")
    void testGetAllMovies_Success() {
        when(movieRepository.findAll()).thenReturn(Arrays.asList(testMovie, testMovieWithRatings));

        List<MovieResponse> result = movieService.getAllMovies();

        assertEquals(2, result.size());
        assertEquals("Test Movie", result.get(0).getTitle());
        assertEquals(0, result.get(0).getTotalRatings());
        
        assertEquals("Inception", result.get(1).getTitle());
        assertEquals(4.66, result.get(1).getAverageRating(), 0.01);
    }

    @Test
    @DisplayName("Should return movie details by ID")
    void testGetMovieById_Success() {
        when(movieRepository.findById(2L)).thenReturn(Optional.of(testMovieWithRatings));

        MovieResponse result = movieService.getMovieById(2L);

        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
        assertEquals(3, result.getTotalRatings());
    }


    @Test
    @DisplayName("Should throw Exception when movie ID not found")
    void testGetMovieById_NotFound() {
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(999L));
    }


    @Test
    @DisplayName("Edge Case: Should return null average when movie has NO ratings")
    void testGetAverageRating_NoRatings() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        Double avg = movieService.getAverageRating(1L);

        assertNull(avg, "Average rating should be null for movies with no ratings"); 
    }

    @Test
    @DisplayName("Edge Case: Should handle NULL ratings list gracefully")
    void testGetAverageRating_NullListSafeguard() {
        Movie brokenMovie = new Movie();
        brokenMovie.setId(3L);
        brokenMovie.setRatings(null); 

        when(movieRepository.findById(3L)).thenReturn(Optional.of(brokenMovie));

        Double avg = movieService.getAverageRating(3L);

        assertNull(avg);
    }
}