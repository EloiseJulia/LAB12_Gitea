package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;
    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    // 1. 测试成功添加评分
    @Test
    @DisplayName("Should successfully add a rating and return response")
    void addRating_success_shouldReturnCreatedRating() {
        // Arrange
        Movie mockMovie = new Movie("Amelie", "JPP", 2001, "Romance");
        mockMovie.setId(1L);
        
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("TestUser");
        request.setStars(5);
        
        // 模拟行为 1: 电影存在
        when(movieRepository.findById(1L)).thenReturn(Optional.of(mockMovie));
        
        // 模拟行为 2: 保存操作返回一个新的 Rating 对象 (并模拟数据库生成 ID)
        when(ratingRepository.save(any(Rating.class))).thenAnswer(invocation -> {
            Rating savedRating = invocation.getArgument(0);
            savedRating.setId(10L); // 赋予一个模拟 ID
            return savedRating;
        });

        // Act
        RatingResponse response = ratingService.addRating(request);

        // Assert
        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals(5, response.getStars());
        // 验证两个 Mock 对象都被调用了一次
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(any(Rating.class)); 
    }

    // 2. 测试尝试为不存在的电影添加评分时抛出异常
    @Test
    @DisplayName("Should throw MovieNotFoundException when adding rating to non-existent movie")
    void addRating_movieNotFound_shouldThrowException() {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(99L); 
        request.setUserName("User");
        request.setStars(4);
        
        // 模拟行为: 找不到电影
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(request);
        });
        
        // 断言: 应该调用 findById，但不应该调用 save
        verify(movieRepository, times(1)).findById(99L);
        verify(ratingRepository, never()).save(any(Rating.class)); 
    }
}