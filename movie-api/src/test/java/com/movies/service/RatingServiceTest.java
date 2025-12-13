// 文件路径: movie-api/src/test/java/com/movies/service/RatingServiceTest.java
package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    // 模拟 Rating 和 Movie 的数据访问层
    @Mock
    private RatingRepository ratingRepository;
    @Mock
    private MovieRepository movieRepository;

    // 注入要测试的服务，Mockito 会自动将 Mock 注入到其构造函数中
    @InjectMocks
    private RatingServiceImpl ratingService;
    
    // --- 辅助数据 ---
    private final Movie mockMovie = new Movie("Test Movie", "Director A", 2020, "Action");
    private final AddRatingRequest mockRequest = new AddRatingRequest(1L, "TestUser", 5, "Good");

    // =========================================================
    // 场景 1: 成功添加一个评分 (核心业务逻辑)
    // =========================================================
    @Test
    void whenAddRating_movieExists_thenSaveAndReturnResponse() {
        // ARRANGE
        // 模拟 movieRepository 成功找到电影
        when(movieRepository.findById(1L)).thenReturn(Optional.of(mockMovie));
        
        // 创建模拟保存的 Rating 实体
        Rating savedRating = new Rating("TestUser", 5, "Good", mockMovie);
        // 模拟 ratingRepository 成功保存并返回实体
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        // ACT
        RatingResponse result = ratingService.addRating(mockRequest);

        // ASSERT
        assertNotNull(result);
        assertEquals(5, result.getStars());
        assertEquals("TestUser", result.getUserName());
        
        // 验证 movieRepository 和 ratingRepository 的方法都被调用
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    // =========================================================
    // 场景 2: 尝试为不存在的电影添加评分 (异常处理)
    // =========================================================
    @Test
    void whenAddRating_movieNotFound_thenThrowsMovieNotFoundException() {
        // ARRANGE
        // 模拟 movieRepository 找不到电影
        when(movieRepository.findById(anyLong())).thenReturn(Optional.empty());

        // ACT & ASSERT
        // 验证调用 addRating 时是否抛出 MovieNotFoundException
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(mockRequest);
        });
        
        // 验证虽然尝试查找了电影，但并没有执行保存操作
        verify(movieRepository, times(1)).findById(anyLong());
        verify(ratingRepository, never()).save(any(Rating.class));
    }
    
    // =========================================================
    // 场景 3: 成功获取某部电影的所有评分
    // =========================================================
    @Test
    void whenGetRatingsByMovieId_ratingsExist_thenReturnList() {
        // ARRANGE
        Long movieId = 1L;
        // 模拟电影存在检查
        when(movieRepository.existsById(movieId)).thenReturn(true); 
        
        // 创建模拟评分列表
        Rating rating1 = new Rating("A", 5, "C1", mockMovie);
        Rating rating2 = new Rating("B", 4, "C2", mockMovie);
        List<Rating> mockRatings = List.of(rating1, rating2);
        
        // 模拟 ratingRepository 返回评分列表
        when(ratingRepository.findByMovieId(movieId)).thenReturn(mockRatings);

        // ACT
        List<RatingResponse> results = ratingService.getRatingsByMovieId(movieId);

        // ASSERT
        assertFalse(results.isEmpty());
        assertEquals(2, results.size());
        // 检查 DTO 转换是否正确
        assertEquals(5, results.get(0).getStars()); 
        verify(ratingRepository, times(1)).findByMovieId(movieId);
    }
    
    // =========================================================
    // 场景 4: 尝试获取不存在的电影的评分 (异常处理)
    // =========================================================
    @Test
    void whenGetRatingsByMovieId_movieNotFound_thenThrowsMovieNotFoundException() {
        // ARRANGE
        Long nonExistentId = 99L;
        // 模拟电影不存在检查
        when(movieRepository.existsById(nonExistentId)).thenReturn(false); 

        // ACT & ASSERT
        // 验证调用时是否抛出 MovieNotFoundException
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.getRatingsByMovieId(nonExistentId);
        });
        
        // 验证未进行 findByMovieId 调用
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }
}