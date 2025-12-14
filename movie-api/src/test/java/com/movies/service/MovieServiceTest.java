package com.movies.service;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    @Test
    void shouldReturnAllMovies() {
        // Arrange
        Movie m1 = new Movie();
        m1.setTitle("Inception");
        Movie m2 = new Movie();
        m2.setTitle("Matrix");
        when(movieRepository.findAll()).thenReturn(Arrays.asList(m1, m2));

        // Act
        // 注意：如果你代码里的方法名叫 findAll，请修改下面这就话
        List<Movie> movies = movieService.getAllMovies();

        // Assert
        assertEquals(2, movies.size());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    void shouldSaveMovie() {
        // Arrange
        Movie movie = new Movie();
        movie.setTitle("Interstellar");
        when(movieRepository.save(any(Movie.class))).thenReturn(movie);

        // Act
        // 注意：如果你代码里的方法名叫 saveMovie，请修改下面这就话
        Movie savedMovie = movieService.addMovie(movie);

        // Assert
        assertNotNull(savedMovie);
        assertEquals("Interstellar", savedMovie.getTitle());
    }

    @Test
    void shouldReturnMovieById() {
        // Arrange
        Movie movie = new Movie();
        movie.setId(1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        // Act
        // 注意：如果你代码里的方法名叫 findMovieById，请修改下面这就话
        Movie found = movieService.getMovieById(1L);

        // Assert
        assertNotNull(found);
        assertEquals(1L, found.getId());
    }
}
