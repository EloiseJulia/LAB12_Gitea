package com.movies.service;
import com.movies.dto.MovieResponse;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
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
    @Mock MovieRepository movieRepository;
    @InjectMocks MovieService movieService;
    @Test
    void getAllMovies_ShouldReturnList() {
        when(movieRepository.findAll()).thenReturn(List.of(new Movie("Inception", "Nolan", 2010, "Sci-Fi")));
        List<MovieResponse> result = movieService.getAllMovies();
        assertEquals(1, result.size());
    }
    @Test
    void getMovieById_ShouldReturnMovie() {
        Movie movie = new Movie("Inception", "Nolan", 2010, "Sci-Fi"); movie.setId(1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        MovieResponse result = movieService.getMovieById(1L);
        assertEquals("Inception", result.getTitle());
    }
}
