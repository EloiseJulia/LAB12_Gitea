package com.movies.movies_api.service;

import com.movies.movies_api.dto.MovieResponse;
import com.movies.movies_api.exception.MovieNotFoundException;
import com.movies.movies_api.model.Movie;
import com.movies.movies_api.model.Rating;
import com.movies.movies_api.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie createMockMovie() {
        Movie movie = new Movie();
        movie.setId(1L);
        movie.setTitle("Inception");
        movie.setDirector("Nolan");
        movie.setReleaseYear(2010);
        movie.setGenre("Sci-Fi");
        movie.setRatings(new ArrayList<>()); 
        return movie;
    }

    @Test
    void testGetMovieById_Success() {
        Movie movie = createMockMovie();
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        MovieResponse response = movieService.getMovieById(1L);

        assertNotNull(response);
        assertEquals("Inception", response.getTitle()); // 假设 Response 里的字段叫 title
        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    void testGetMovieById_NotFound() {
        when(movieRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(99L);
        });
    }

    @Test
    void testGetAverageRating_Calculation() {
        Movie movie = createMockMovie();
        Rating r1 = new Rating(); r1.setStars(5);
        Rating r2 = new Rating(); r2.setStars(3);
        movie.setRatings(Arrays.asList(r1, r2));

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        Double avg = movieService.getAverageRating(1L);

        assertNotNull(avg);
        assertEquals(4.0, avg);
    }

    @Test
    void testDeleteMovie_Success() {
        when(movieRepository.existsById(1L)).thenReturn(true);

        movieService.deleteMovie(1L);

        verify(movieRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteMovie_NotFound() {
        when(movieRepository.existsById(1L)).thenReturn(false);

        assertThrows(MovieNotFoundException.class, () -> movieService.deleteMovie(1L));
        verify(movieRepository, never()).deleteById(anyLong());
    }
}