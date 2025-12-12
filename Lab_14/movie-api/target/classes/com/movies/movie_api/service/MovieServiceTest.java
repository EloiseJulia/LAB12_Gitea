package com.movies.movie_api.service;

import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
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

    private Movie testMovie;

    @BeforeEach
    void setUp() {
        // 使用我们之前手动写的构造函数
        testMovie = new Movie(1L, "Inception", "Christopher Nolan", 2010);
    }

    @Test
    void shouldReturnAllMovies() {
        // 模拟数据库返回两个电影
        when(movieRepository.findAll())
                .thenReturn(Arrays.asList(testMovie, new Movie(2L, "Matrix", "Wachowski", 1999)));

        List<Movie> movies = movieService.getAllMovies();

        assertEquals(2, movies.size());
        verify(movieRepository, times(1)).findAll();
    }

    @Test
    void shouldSaveMovie() {
        // 模拟保存操作
        when(movieRepository.save(any(Movie.class))).thenReturn(testMovie);

        Movie savedMovie = movieService.addMovie(testMovie);

        assertNotNull(savedMovie);
        assertEquals("Inception", savedMovie.getTitle());
    }

    @Test
    void shouldGetMovieById() {
        // 模拟根据ID查找
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        Movie foundMovie = movieService.getMovieById(1L);

        assertNotNull(foundMovie);
        assertEquals(1L, foundMovie.getId());
    }
}