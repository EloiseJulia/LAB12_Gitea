package com.movies.service;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieServiceImpl movieService;

    private Movie movie;
    private Rating rating;

    @BeforeEach
    void setUp() {
        movie = new Movie();
        movie.setId(1L);
        movie.setTitle("Inception");

        rating = new Rating();
        rating.setScore(5);
    }

    @Test
    void addMovie_shouldSaveAndReturnMovie() {
        when(movieRepository.save(movie)).thenReturn(movie);

        Movie savedMovie = movieService.addMovie(movie);

        assertNotNull(savedMovie);
        assertEquals("Inception", savedMovie.getTitle());
        verify(movieRepository, times(1)).save(movie);
    }

    @Test
    void getAllMovies_shouldReturnMovieList() {
        when(movieRepository.findAll()).thenReturn(List.of(movie));

        List<Movie> movies = movieService.getAllMovies();

        assertEquals(1, movies.size());
        assertEquals("Inception", movies.get(0).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    void addRating_shouldAttachMovieAndSaveRating() {
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Rating savedRating = movieService.addRating(1L, rating);

        assertNotNull(savedRating);
        assertEquals(movie, savedRating.getMovie());
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(rating);
    }

    @Test
    void addRating_shouldThrowExceptionWhenMovieNotFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> movieService.addRating(99L, rating)
        );

        assertTrue(exception.getMessage().contains("Movie not found"));
        verify(movieRepository, times(1)).findById(99L);
        verify(ratingRepository, never()).save(any());
    }
}
