package com.movies.movie_api.service;

import com.movies.movie_api.model.Movie;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.exception.MovieNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTests {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    public void createMovie_Success() {
        // Arrange
        Movie movie = new Movie();
        movie.setTitle("Inception");
        movie.setDirector("Christopher Nolan");
        movie.setReleaseYear(2010);

        when(movieRepository.save(any(Movie.class))).thenReturn(movie);

        // Act
        Movie savedMovie = movieService.createMovie(movie);

        // Assert
        assertThat(savedMovie.getTitle()).isEqualTo("Inception");
        verify(movieRepository, times(1)).save(any(Movie.class));
    }

    @Test
    public void getMovieById_Success() {
        // Arrange
        Long movieId = 1L;
        Movie movie = new Movie();
        movie.setId(movieId);
        movie.setTitle("The Matrix");

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        // Act
        Movie foundMovie = movieService.getMovieById(movieId);

        // Assert
        assertThat(foundMovie.getId()).isEqualTo(movieId);
        assertThat(foundMovie.getTitle()).isEqualTo("The Matrix");
    }

    @Test
    public void getMovieById_NotFound() {
        // Arrange
        Long movieId = 999L;
        when(movieRepository.findById(movieId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(movieId);
        });
    }
}