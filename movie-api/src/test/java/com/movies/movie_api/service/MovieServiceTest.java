package com.movies.movie_api.service;

import com.movies.movie_api.dto.MovieResponse;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    // 1. 模拟 Repository，不连接真实数据库
    @Mock
    private MovieRepository movieRepository;

    // 2. 注入 Mock 到 Service 中
    @InjectMocks
    private MovieService movieService;

    // --- 测试用例 1: 获取所有电影 (正常情况) ---
    @Test
    @DisplayName("Should return all movies properly mapped to DTOs")
    void shouldReturnAllMovies() {
        // Arrange (准备数据)
        Movie movie1 = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        Movie movie2 = new Movie("Titanic", "Cameron", 1997, "Romance");
        // 当 repository.findAll 被调用时，返回我们伪造的列表
        when(movieRepository.findAll()).thenReturn(Arrays.asList(movie1, movie2));

        // Act (执行动作)
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert (验证结果)
        assertEquals(2, result.size(), "Should return 2 movies");
        assertEquals("Inception", result.get(0).getTitle());
        assertEquals("Titanic", result.get(1).getTitle());
        
        // 验证 repository 确实被调用了一次
        verify(movieRepository, times(1)).findAll();
    }

    // --- 测试用例 2: 根据ID获取电影 (正常情况) ---
    @Test
    @DisplayName("Should return movie details when ID exists")
    void shouldReturnMovieById() {
        // Arrange
        Long movieId = 1L;
        Movie movie = new Movie("The Godfather", "Coppola", 1972, "Crime");
        movie.setId(movieId);
        
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        // Act
        MovieResponse result = movieService.getMovieById(movieId);

        // Assert
        assertNotNull(result);
        assertEquals("The Godfather", result.getTitle());
        assertEquals(1972, result.getReleaseYear());
    }

    // --- 测试用例 3: 异常处理 (电影未找到) ---
    @Test
    @DisplayName("Should throw MovieNotFoundException when ID does not exist")
    void shouldThrowExceptionWhenMovieNotFound() {
        // Arrange
        Long invalidId = 999L;
        // 模拟数据库找不到数据返回 empty
        when(movieRepository.findById(invalidId)).thenReturn(Optional.empty());

        // Act & Assert (断言会抛出特定异常)
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(invalidId);
        }, "Should throw exception if movie not found");
    }

    // --- 测试用例 4: 计算平均分 (业务逻辑测试) ---
    @Test
    @DisplayName("Should calculate average rating correctly")
    void shouldCalculateAverageRating() {
        // Arrange
        Long movieId = 1L;
        Movie movie = new Movie("Matrix", "Wachowskis", 1999, "Sci-Fi");
        
        // 模拟该电影有两个评分: 5分 和 3分
        Rating r1 = new Rating(movie, "User1", 5, "Good");
        Rating r2 = new Rating(movie, "User2", 3, "Okay");
        movie.setRatings(Arrays.asList(r1, r2));

        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        // Act
        Double average = movieService.getAverageRating(movieId);

        // Assert
        // (5 + 3) / 2 = 4.0
        assertEquals(4.0, average, 0.01, "Average should be 4.0");
    }
}