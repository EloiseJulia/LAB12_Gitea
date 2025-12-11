package com.movies.service;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieServiceImpl movieService;

    @Test
    void testAddMovie() {
        Movie movie = new Movie("Test Movie", 2023, "Director");
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);

        Movie result = movieService.addMovie(movie);

        assertNotNull(result);
        assertEquals("Test Movie", result.getTitle());
    }

    @Test
    void testGetAllMovies() {
        when(movieRepository.findAll()).thenReturn(
                List.of(new Movie(1L, "Movie A", 2024, "Director A"))
        );

        List<Movie> movies = movieService.getAllMovies();
        assertEquals(1, movies.size());
        assertEquals("Movie A", movies.get(0).getTitle());
    }

    @Test
    void testAddRatingSuccess() {
        Movie movie = new Movie(1L, "Test", 2023, "Dir");
        Rating rating = new Rating();
        rating.setScore(8);

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating);

        Rating r = movieService.addRating(1L, rating);

        assertEquals(8, r.getScore());
    }

    @Test
    void testAddRatingMovieNotFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                movieService.addRating(99L, new Rating())
        );

        assertTrue(ex.getMessage().contains("Movie not found"));
    }
}
