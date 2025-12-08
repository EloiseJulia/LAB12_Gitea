package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// 启用 Mockito 注解
@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    // @Mock: 模拟 MovieRepository，它不会真正连接数据库
    @Mock
    private MovieRepository movieRepository;
    
    // MovieService 的构造函数依赖 RatingRepository，也需要模拟
    @Mock
    private RatingRepository ratingRepository; 

    // @InjectMocks: 注入被测试的对象，Mockito 会自动将 @Mock 注入到它的构造函数中
    @InjectMocks
    private MovieService movieService;

    private Movie testMovie;

    @BeforeEach
    void setUp() {
        // 每次测试前准备一个包含评分的电影对象
        testMovie = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        testMovie.setId(1L);

        // 添加评分：(5 + 3 + 4) = 12
        testMovie.getRatings().add(new Rating(testMovie, "User1", 5, "Great"));
        testMovie.getRatings().add(new Rating(testMovie, "User2", 3, "OK"));
        testMovie.getRatings().add(new Rating(testMovie, "User3", 4, "Good"));
    }

    // 1. 测试成功获取电影及其平均评分的计算是否正确
    @Test
    @DisplayName("Should return movie details and calculate correct average rating")
    void getMovieById_success_shouldReturnMovieAndAverage() {
        // Arrange (准备阶段)
        // 模拟 movieRepository.findById(1L) 的行为：返回我们准备好的 testMovie
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act (执行阶段)
        MovieResponse response = movieService.getMovieById(1L);

        // Assert (断言阶段)
        assertNotNull(response);
        assertEquals("Inception", response.getTitle());
        // 平均值应该是 12 / 3 = 4.0
        assertEquals(4.0, response.getAverageRating()); 
        assertEquals(3, response.getTotalRatings());
        // 验证 Mock 对象被调用了一次
        verify(movieRepository, times(1)).findById(1L); 
    }

    // 2. 测试找不到电影时是否抛出正确的异常
    @Test
    @DisplayName("Should throw MovieNotFoundException when movie not found")
    void getMovieById_notFound_shouldThrowException() {
        // Arrange
        // 模拟找不到电影
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        // 断言当执行 getMovieById(99L) 时，会抛出 MovieNotFoundException 异常
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(99L);
        });
    }

    // 3. 测试没有评分的电影是否返回 null 平均值
    @Test
    @DisplayName("Should return null average rating when movie has no ratings")
    void getMovieById_noRatings_shouldReturnNullAverage() {
        // Arrange
        Movie movieNoRatings = new Movie("Dune", "Villeneuve", 2021, "Sci-Fi");
        movieNoRatings.setId(2L);
        
        when(movieRepository.findById(2L)).thenReturn(Optional.of(movieNoRatings));

        // Act
        MovieResponse response = movieService.getMovieById(2L);

        // Assert
        assertNotNull(response);
        assertNull(response.getAverageRating());
        assertEquals(0, response.getTotalRatings());
    }
}