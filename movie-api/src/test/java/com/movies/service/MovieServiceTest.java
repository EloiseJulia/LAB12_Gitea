package com.movies.service;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository repository;

    @InjectMocks
    private MovieService service;

    // Test 1: 获取列表
    @Test
    void shouldReturnAllMovies() {
        when(repository.findAll()).thenReturn(List.of(new Movie("Inception", "Nolan", 2010)));
        List<Movie> movies = service.getAllMovies();
        assertEquals(1, movies.size());
    }

    // Test 2: 添加电影
    @Test
    void shouldAddMovie() {
        Movie movie = new Movie("Dune", "Villeneuve", 2021);
        when(repository.save(any(Movie.class))).thenReturn(movie);
        Movie saved = service.addMovie(movie);
        assertNotNull(saved);
        assertEquals("Dune", saved.getTitle());
    }

    // Test 3: 根据ID获取电影
    @Test
    void shouldGetMovieById() {
        Movie movie = new Movie("Titanic", "Cameron", 1997);
        when(repository.findById(1L)).thenReturn(Optional.of(movie));
        Movie found = service.getMovieById(1L);
        assertEquals("Titanic", found.getTitle());
    }

    // Test 4 (异常测试): 找不到电影报错
    @Test
    void shouldThrowExceptionWhenMovieNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.getMovieById(99L));
    }
}