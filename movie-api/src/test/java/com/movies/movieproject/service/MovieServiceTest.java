package com.movies.movieproject.service;

import com.movies.movieproject.dto.MovieResponse;
import com.movies.movieproject.exception.MovieNotFoundException;
import com.movies.movieproject.model.Movie;
import com.movies.movieproject.model.Rating;
import com.movies.movieproject.repository.MovieRepository;
import com.movies.movieproject.repository.RatingRepository;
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

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie testMovie;
    private List<Rating> testRatings;

    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Inception");
        testMovie.setDirector("Christopher Nolan");
        testMovie.setReleaseYear(2010);
        testMovie.setGenre("Sci-Fi");
        testMovie.setCreatedAt(LocalDateTime.now());
        testMovie.setUpdatedAt(LocalDateTime.now());

        Rating rating1 = new Rating();
        rating1.setId(1L);
        rating1.setMovie(testMovie);
        rating1.setUserName("Alice");
        rating1.setStars(5);
        rating1.setComment("Amazing movie!");

        Rating rating2 = new Rating();
        rating2.setId(2L);
        rating2.setMovie(testMovie);
        rating2.setUserName("Bob");
        rating2.setStars(4);
        rating2.setComment("Great!");

        testRatings = Arrays.asList(rating1, rating2);
        testMovie.setRatings(testRatings);
    }

    @Test
    @DisplayName("Should return all movies successfully")
    void testGetAllMovies() {
        List<Movie> movies = Arrays.asList(testMovie);
        when(movieRepository.findAll()).thenReturn(movies);

        List<MovieResponse> result = movieService.getAllMovies();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        assertEquals("Christopher Nolan", result.get(0).getDirector());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return movie by ID successfully")
    void testGetMovieById() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        MovieResponse result = movieService.getMovieById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Inception", result.getTitle());
        assertEquals(2010, result.getReleaseYear());
        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw MovieNotFoundException when movie ID does not exist")
    void testGetMovieByIdNotFound() {
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(999L);
        });
        verify(movieRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("Should calculate average rating correctly")
    void testGetAverageRating() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(testRatings);

        Double average = movieService.getAverageRating(1L);

        assertNotNull(average);
        assertEquals(4.5, average, 0.01);
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("Should return null when movie has no ratings")
    void testGetAverageRatingNoRatings() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(new ArrayList<>());

        Double average = movieService.getAverageRating(1L);

        assertNull(average);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("Should throw exception when calculating average for non-existent movie")
    void testGetAverageRatingMovieNotFound() {
        when(movieRepository.existsById(999L)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getAverageRating(999L);
        });
        verify(movieRepository, times(1)).existsById(999L);
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }
}
