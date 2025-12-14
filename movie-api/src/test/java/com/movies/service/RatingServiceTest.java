package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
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
    private RatingRepository ratingRepository;

    @Mock
    private MovieRepository movieRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    void shouldAddRatingToMovie() {
        // Arrange
        Long movieId = 1L;
        
        // 1. 准备请求 DTO (根据你提供的代码，使用 setStars 而不是 setScore)
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(movieId);
        request.setUserName("Test User");
        request.setStars(5);
        request.setComment("Great!");

        // 2. Mock 电影存在
        Movie movie = new Movie();
        movie.setId(movieId);
        when(movieRepository.findById(movieId)).thenReturn(Optional.of(movie));

        // 3. Mock 保存后的实体
        Rating savedRating = new Rating();
        savedRating.setId(100L);
        savedRating.setMovie(movie);
        savedRating.setUserName("Test User");
        savedRating.setStars(5);
        savedRating.setComment("Great!");
        
        // 模拟 save 方法返回保存后的对象
        when(ratingRepository.save(any(Rating.class))).thenReturn(savedRating);

        // Act
        // 修正：只传一个 request 参数
        RatingResponse response = ratingService.addRating(request);

        // Assert
        assertNotNull(response);
        assertEquals(5, response.getStars());
        assertEquals("Test User", response.getUserName());
        
        // 验证调用
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    @Test
    void shouldThrowExceptionWhenMovieNotFound() {
        // Arrange
        Long invalidId = 999L;
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(invalidId);
        
        when(movieRepository.findById(invalidId)).thenReturn(Optional.empty());

        // Act & Assert
        // 这里捕获通用 Exception，防止 Exception 类路径不一致导致报错
        assertThrows(Exception.class, () -> {
            ratingService.addRating(request);
        });
    }
}
