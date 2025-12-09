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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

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
        testRating.setMovie(testMovie);
        testRating.setStars(5);
        testRating.setComment("Great movie!");
    }

    @Test
    void getAllMovies_ShouldReturnListOfMovies() {
        when(movieRepository.findAll()).thenReturn(Arrays.asList(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.singletonList(testRating));

        List<MovieResponse> movies = movieService.getAllMovies();

        assertNotNull(movies);
        assertEquals(1, movies.size());
        assertEquals("Test Movie", movies.get(0).getTitle());
    }

    @Test
    void getMovieById_ShouldReturnMovie_WhenFound() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Collections.singletonList(testRating));

        MovieResponse movieResponse = movieService.getMovieById(1L);

        assertNotNull(movieResponse);
        assertEquals(1L, movieResponse.getId());
        assertEquals("Test Movie", movieResponse.getTitle());
    }

    @Test
    void getMovieById_ShouldThrowException_WhenNotFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(99L));
    }

    @Test
    void getAverageRating_ShouldReturnCorrectAverage() {
        Rating rating1 = new Rating();
        rating1.setStars(4);
        Rating rating2 = new Rating();
        rating2.setStars(5);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList(rating1, rating2));

        Double average = movieService.getAverageRating(1L);

        assertNotNull(average);
        assertEquals(4.5, average);
    }
}

