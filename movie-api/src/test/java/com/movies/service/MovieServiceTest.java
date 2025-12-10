package com.movies.movie.service;

import com.movies.movie.dto.MovieResponse;
import com.movies.movie.exception.MovieNotFoundException;
import com.movies.movie.model.Movie;
import com.movies.movie.repository.MovieRepository;
import com.movies.movie.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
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
    void getAllMovies_returnsMappedResponses() {
        Movie movie = new Movie("The Shawshank Redemption", "Frank Darabont", 1994, "Drama");
        movie.setId(1L);
        when(movieRepository.findAll()).thenReturn(List.of(movie));

        var result = movieService.getAllMovies();

        assertNotNull(result);
        assertEquals(1, result.size());
        MovieResponse response = result.get(0);
        assertEquals(movie.getTitle(), response.getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    void getMovieById_existingId_returnsResponse() {
        Movie movie = new Movie("Titanic", "James Cameron", 1997, "Drama");
        movie.setId(5L);
        when(movieRepository.findById(5L)).thenReturn(Optional.of(movie));
        MovieResponse response = movieService.getMovieById(5L);

        assertNotNull(response);
        assertEquals(5L, response.getId());
        assertEquals("Titanic", response.getTitle());
    }

    @Test
    void getAverageRating_noRatings_returnsNull() {
        when(ratingRepository.findByMovieId(100L)).thenReturn(List.of());

        Double average = movieService.getAverageRating(100L);

        assertNull(average);
    }

    @Test
    void getMovieById_notFound_throws() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> movieService.getMovieById(99L));
    }
}
