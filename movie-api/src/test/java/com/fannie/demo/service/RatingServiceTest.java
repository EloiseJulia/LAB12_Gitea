package com.fannie.demo.service;

import com.fannie.demo.model.Movie;
import com.fannie.demo.model.Rating;
import com.fannie.demo.repository.RatingRepository;
import com.fannie.demo.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// 使用 MockitoExtension 启用 Mockito 注解
@ExtendWith(MockitoExtension.class)
public class RatingServiceTest {

    // 模拟依赖项：RatingRepository 和 MovieService
    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MovieService movieService;

    // 注入被测试的服务 RatingService
    @InjectMocks
    private RatingService ratingService;

    private final Long MOVIE_ID = 1L;

    // 1. 成功添加有效评分的单元测试 (测试 MovieService/Repository 被正确调用)
    @Test
    void shouldAddRatingSuccessfully() {
        // Arrange (准备)
        Movie mockMovie = new Movie(MOVIE_ID, "Test Movie", "Action");
        Rating mockRating = new Rating(null, 5, mockMovie);
        
        // 当调用 movieService.findById(1L) 时，返回模拟电影
        when(movieService.findById(MOVIE_ID)).thenReturn(mockMovie);
        // 当调用 ratingRepository.save() 时，返回模拟的保存后的 Rating 对象
        when(ratingRepository.save(any(Rating.class))).thenReturn(mockRating);

        // Act (执行)
        Rating result = ratingService.addRating(MOVIE_ID, 5);

        // Assert (断言)
        assertNotNull(result, "返回的评分对象不应为空");
        assertEquals(5, result.getScore(), "评分应为5");
        // 验证 movieService.findById() 和 ratingRepository.save() 恰好被调用一次
        verify(movieService, times(1)).findById(MOVIE_ID);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    // 2. 异常测试：尝试添加范围外的低分 (测试 IllegalArgumentException)
    @Test
    void shouldThrowExceptionWhenScoreIsTooLow() {
        // Arrange: 无需 Mock 任何外部调用，因为验证逻辑在服务层内部

        // Act & Assert (执行与断言异常)
        // 使用 assertThrows 断言抛出正确的异常类型
        assertThrows(IllegalArgumentException.class, () -> {
            ratingService.addRating(MOVIE_ID, 0); // 尝试添加 0 分
        }, "分数过低时应抛出 IllegalArgumentException");
        
        // 确保没有进行数据库操作
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    // 3. 异常测试：尝试为不存在的电影添加评分 (测试 ResourceNotFoundException)
    @Test
    void shouldThrowExceptionWhenMovieNotFound() {
        // Arrange
        // 当调用 movieService.findById() 时，抛出 ResourceNotFoundException
        when(movieService.findById(MOVIE_ID)).thenThrow(
            new ResourceNotFoundException("Movie not found with ID: " + MOVIE_ID));

        // Act & Assert (执行与断言异常)
        assertThrows(ResourceNotFoundException.class, () -> {
            ratingService.addRating(MOVIE_ID, 4); 
        }, "电影不存在时应抛出 ResourceNotFoundException");
        
        // 确保没有进行数据库操作
        verify(movieService, times(1)).findById(MOVIE_ID);
        verify(ratingRepository, never()).save(any(Rating.class));
    }
}