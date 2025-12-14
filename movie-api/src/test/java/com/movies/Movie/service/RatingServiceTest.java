package com.movies.Movie.service;

import com.movies.Movie.model.Movie;
import com.movies.Movie.repository.MovieRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private MovieRepository repository;

    @InjectMocks
    private RatingService ratingService;

    // 测试 1: 正常更新评分 (Happy Path)
    @Test
    @DisplayName("Should update rating successfully when input is valid")
    void updateRating_Success() {
        // Arrange (准备数据)
        Long movieId = 1L;
        double newRating = 8.5;
        Movie existingMovie = new Movie(movieId, "Inception", "Nolan", 2010, 5.0);
        
        // 当查询ID为1时，返回这部电影
        when(repository.findById(movieId)).thenReturn(Optional.of(existingMovie));
        // 当保存时，返回保存的对象
        when(repository.save(any(Movie.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act (执行动作)
        Movie result = ratingService.updateRating(movieId, newRating);

        // Assert (断言验证)
        assertEquals(newRating, result.getRating());
        verify(repository).save(existingMovie); // 验证 save 方法被调用了一次
    }

    // 测试 2: 评分过低 (Edge Case / Exception)
    @Test
    @DisplayName("Should throw exception when rating is negative")
    void updateRating_ThrowsWhenNegative() {
        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            ratingService.updateRating(1L, -1.0);
        });

        assertEquals("Rating must be between 0 and 10", exception.getMessage());
        // 验证没有调用数据库查询或保存
        verifyNoInteractions(repository);
    }

    // 测试 3: 评分过高 (Edge Case / Exception)
    @Test
    @DisplayName("Should throw exception when rating is greater than 10")
    void updateRating_ThrowsWhenTooHigh() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            ratingService.updateRating(1L, 10.1);
        });
    }

    // 测试 4: 电影不存在 (Edge Case)
    @Test
    @DisplayName("Should throw exception when movie ID does not exist")
    void updateRating_ThrowsWhenMovieNotFound() {
        // Arrange
        Long nonExistentId = 99L;
        when(repository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            ratingService.updateRating(nonExistentId, 5.0);
        });

        assertTrue(exception.getMessage().contains("Movie not found"));
    }
}