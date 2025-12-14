// 文件路径: movie-api/src/test/java/com/movies/service/MovieServiceTest.java
package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    // 模拟数据层
    @Mock
    private MovieRepository movieRepository;

    // 注入要测试的服务，Mockito 会自动将 Mock 注入到其构造函数中
    @InjectMocks
    private MovieServiceImpl movieService; // 使用您的实现类名

    // 测试 1: 成功根据 ID 查找电影并计算平均分
    @Test
    void whenGetMovieById_withRatings_thenReturnCorrectAverage() {
        // ARRANGE
        Movie testMovie = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        // 创建带有评分的电影
        testMovie.getRatings().add(new Rating("User1", 5, "Great", testMovie));
        testMovie.getRatings().add(new Rating("User2", 3, "OK", testMovie));
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // ACT
        MovieResponse result = movieService.getMovieById(1L);

        // ASSERT
        assertEquals("Inception", result.getTitle());
        // (5 + 3) / 2 = 4.0
        assertEquals(4.0, result.getAverageRating(), 0.01); // 允许误差
        verify(movieRepository, times(1)).findById(1L); // 验证方法调用了一次
    }

    // 测试 2: 查找不存在的电影时抛出异常
    @Test
    void whenGetMovieById_NotFound_thenThrowsException() {
        // ARRANGE
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(99L);
        });
        verify(movieRepository, times(1)).findById(99L);
    }
    
    // 测试 3: 查找所有电影列表（空列表情况）
    @Test
    void whenGetAllMovies_emptyList_thenReturnEmptyList() {
        // ARRANGE
        when(movieRepository.findAll()).thenReturn(List.of());

        // ACT
        List<MovieResponse> result = movieService.getAllMovies();

        // ASSERT
        assertTrue(result.isEmpty());
    }
}