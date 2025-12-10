package com.movies.service;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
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

    @InjectMocks
    private MovieService movieService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void addMovie_savesMovie() {
        Movie movie = new Movie("The Matrix", 1999);
        when(movieRepository.save(movie)).thenReturn(movie);

        Movie saved = movieService.addMovie(movie);

        assertNotNull(saved);
        assertEquals("The Matrix", saved.getTitle());
        verify(movieRepository, times(1)).save(movie);
    }

    @Test
    void findById_existing_returnsMovie() {
        Movie movie = new Movie("Inception", 2010);
        movie.setId(1L);
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        Optional<Movie> result = movieService.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void findAll_returnsList() {
        when(movieRepository.findAll()).thenReturn(List.of(new Movie("A",2000)));

        List<Movie> list = movieService.findAll();

        assertFalse(list.isEmpty());
        verify(movieRepository, times(1)).findAll();
    }
}
