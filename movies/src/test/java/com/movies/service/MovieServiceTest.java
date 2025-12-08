package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void getAllMovies_returnsMovieResponseList() {
        Movie movie = new Movie("My Title", "Director", 2020, "Drama");
        movie.setId(1L);

        Rating r = new Rating(movie, "alice", 4, "Nice");
        r.setId(10L);

        when(movieRepository.findAll()).thenReturn(List.of(movie));
        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of(r));

        List<MovieResponse> responses = movieService.getAllMovies();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        MovieResponse resp = responses.get(0);
        assertEquals("My Title", resp.getTitle());
        assertEquals(4.0, resp.getAverageRating());
        assertEquals(1, resp.getTotalRatings());
    }

    @Test
    void getMovieById_notFound_throws() {
        when(movieRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(2L));
    }

    @Test
    void getAverageRating_computesAverageRounded() {
        when(movieRepository.existsById(1L)).thenReturn(true);
        Movie movie = new Movie("T", "D", 2021, "G");
        movie.setId(1L);

        Rating a = new Rating(movie, "u1", 3, "");
        Rating b = new Rating(movie, "u2", 4, "");

        when(ratingRepository.findByMovieId(1L)).thenReturn(List.of(a, b));

        Double avg = movieService.getAverageRating(1L);

        assertEquals(3.5, avg);
    }

    @Test
    void getMovieById_returnsResponse_withNoRatings() {
        Movie movie = new Movie("NoRatings", "Dir", 2000, "None");
        movie.setId(5L);

        when(movieRepository.findById(5L)).thenReturn(Optional.of(movie));
        when(ratingRepository.findByMovieId(5L)).thenReturn(List.of());

        MovieResponse resp = movieService.getMovieById(5L);

        assertNotNull(resp);
        assertEquals("NoRatings", resp.getTitle());
        assertEquals(0.0, resp.getAverageRating());
        assertEquals(0, resp.getTotalRatings());
    }

    @Test
    void getAverageRating_noRatings_returnsZero() {
        when(movieRepository.existsById(10L)).thenReturn(true);
        when(ratingRepository.findByMovieId(10L)).thenReturn(List.of());

        Double avg = movieService.getAverageRating(10L);

        assertEquals(0.0, avg);
    }
}
