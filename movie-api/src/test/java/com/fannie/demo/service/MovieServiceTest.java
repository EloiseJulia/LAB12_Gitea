package com.fannie.demo.service;

import com.fannie.demo.model.Movie;
import com.fannie.demo.repository.MovieRepository;
import com.fannie.demo.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private MovieService movieService;

    private final Long MOVIE_ID = 1L;

    // 1. 测试成功通过 ID 找到电影
    @Test
    void shouldFindMovieByIdSuccessfully() {
        // Arrange
        Movie mockMovie = new Movie(MOVIE_ID, "Inception", "Sci-Fi");
        when(movieRepository.findById(MOVIE_ID)).thenReturn(Optional.of(mockMovie));

        // Act
        Movie result = movieService.findById(MOVIE_ID);

        // Assert
        assertNotNull(result);
        assertEquals("Inception", result.getTitle());
        verify(movieRepository, times(1)).findById(MOVIE_ID);
    }

    // 2. 测试查找不存在的电影时抛出异常 (考试要求测试异常)
    @Test
    void shouldThrowExceptionWhenMovieNotFound() {
        // Arrange
        when(movieRepository.findById(MOVIE_ID)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            movieService.findById(MOVIE_ID);
        }, "查找不存在的电影时应抛出 ResourceNotFoundException");
        
        verify(movieRepository, times(1)).findById(MOVIE_ID);
    }

    // 3. 测试成功保存电影
    @Test
    void shouldSaveMovieSuccessfully() {
        // Arrange
        Movie newMovie = new Movie(null, "Dune", "Sci-Fi");
        Movie savedMovie = new Movie(2L, "Dune", "Sci-Fi");
        when(movieRepository.save(newMovie)).thenReturn(savedMovie);

        // Act
        Movie result = movieService.save(newMovie);

        // Assert
        assertNotNull(result.getId());
        assertEquals("Dune", result.getTitle());
        verify(movieRepository, times(1)).save(newMovie);
    }
}
