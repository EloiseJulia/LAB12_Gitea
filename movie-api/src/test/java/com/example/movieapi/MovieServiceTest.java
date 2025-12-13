package com.example.movieapi;

import com.example.movieapi.entity.Movie;
import com.example.movieapi.repository.MovieRepository;
import com.example.movieapi.service.MovieService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository repository;

    @InjectMocks
    private MovieService service;

    private Movie movie;

    @BeforeEach
    void setUp() {
        movie = new Movie();
        movie.setId(1L);
        movie.setTitle("Test Movie");
        movie.setRating(0.0);
        movie.setVoteCount(0);
    }

    @Test
    void shouldCreateMovie() {
        when(repository.save(any(Movie.class))).thenReturn(movie);

        Movie saved = service.save(movie);

        assertNotNull(saved.getId());
        assertEquals("Test Movie", saved.getTitle());
        verify(repository).save(movie);
    }

    @Test
    void shouldRateMovieSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(movie));
        when(repository.save(any(Movie.class))).thenReturn(movie);

        Movie rated = service.rate(1L, 9.0);

        assertEquals(9.0, rated.getRating());
        assertEquals(1, rated.getVoteCount());
    }

    @Test
    void shouldThrowExceptionWhenMovieNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.findById(999L));
    }
}