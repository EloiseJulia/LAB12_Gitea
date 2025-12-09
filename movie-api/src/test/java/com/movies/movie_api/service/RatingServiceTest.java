package com.movies.movie_api.service;

import com.movies.movie_api.dto.AddRatingRequest;
import com.movies.movie_api.dto.RatingResponse;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    // 需要 Mock 两个 Repository
    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingService ratingService;

    // --- 测试用例 1: 成功添加评分 ---
    @Test
    @DisplayName("Should add rating successfully when movie exists")
    void shouldAddRatingSuccessfully() {
        // Arrange (准备数据)
        Long movieId = 1L;
        
        // 1. 准备请求 DTO
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        request.setUserName("TestUser");
        request.setStars(5);
        request.setComment("Great!");

        // 2. 模拟 Movie 存在
        Movie movie = new Movie();
        movie.setId(movieId);
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        // 3. 模拟 Rating 保存操作 (当 save 被调用时，返回带有 ID 的对象)
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> {
            Rating savedRating = invocation.getArgument(0);
            savedRating.setId(100L); // 模拟数据库生成 ID
            savedRating.setCreatedAt(LocalDateTime.now());
            return savedRating;
        });

        // Act (执行)
        RatingResponse response = ratingService.addRating(request);

        // Assert (验证)
        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("TestUser", response.getUserName());
        assertEquals(5, response.getStars());

        // 验证 save 方法是否被调用
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    // --- 测试用例 2: 给不存在的电影评分 (异常情况) ---
    @Test
    @DisplayName("Should throw exception when adding rating to non-existent movie")
    void shouldThrowExceptionWhenAddingRatingToUnknownMovie() {
        // Arrange
        Long nonExistentId = 999L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(nonExistentId);

        // 模拟电影找不到
        when(movieRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(request);
        }, "Should throw MovieNotFoundException");

        // 关键验证：确保如果电影没找到，我们绝对没有调用 save 保存数据
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    // --- 测试用例 3: 获取某部电影的所有评分 (正常情况) ---
    @Test
    @DisplayName("Should return list of ratings for a movie")
    void shouldGetRatingsByMovieId() {
        // Arrange
        Long movieId = 1L;

        // 1. 模拟电影存在检查 (你的 Service 代码里如果有 existsById 检查)
        // 注意：如果你之前的 RatingService 代码里写了 if (!movieRepository.existsById(movieId))，这里必须 Mock
        when(movieRepository.existsById(movieId)).thenReturn(true);

        // 2. 模拟返回评分列表
        Movie movie = new Movie();
        movie.setId(movieId);
        Rating r1 = new Rating(movie, "User1", 4, "Good");
        Rating r2 = new Rating(movie, "User2", 2, "Bad");
        
        when(ratingRepository.findByMovieId(movieId)).thenReturn(Arrays.asList(r1, r2));

        // Act
        List<RatingResponse> responses = ratingService.getRatingsByMovieId(movieId);

        // Assert
        assertEquals(2, responses.size());
        assertEquals(4, responses.get(0).getStars());
        assertEquals(2, responses.get(1).getStars());
    }
}