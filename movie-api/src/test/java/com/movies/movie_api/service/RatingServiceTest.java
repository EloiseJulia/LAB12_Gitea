package com.movies.movie_api.service;

import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.entity.Rating;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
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

    private Movie avatar;
    private Rating rating1;
    private Rating rating2;

    @BeforeEach
    void setUp() {
        // Arrange: Setup data
        avatar = new Movie("Avatar", 2009);
        avatar.setId(1L);

        rating1 = new Rating(10, avatar);
        rating2 = new Rating(5, avatar);
    }

    /**
     * 测试 1：成功创建评分 (Unit Test)
     */
    @Test
    void createRating_shouldSaveRatingSuccessfully() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(avatar));
        when(ratingRepository.save(any(Rating.class))).thenReturn(rating1);

        // Act
        Rating createdRating = ratingService.createRating(1L, 10);

        // Assert
        assertNotNull(createdRating);
        assertEquals(10, createdRating.getScore());
        assertEquals(avatar, createdRating.getMovie());
        verify(ratingRepository, times(1)).save(any(Rating.class));
    }

    /**
     * 测试 2：根据电影 ID 获取所有评分 (Unit Test)
     */
    @Test
    void getRatingsByMovieId_shouldReturnListOfRatings() {
        // Arrange
        List<Rating> expectedRatings = Arrays.asList(rating1, rating2);
        when(ratingRepository.findByMovieId(1L)).thenReturn(expectedRatings);

        // Act
        List<Rating> actualRatings = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertEquals(2, actualRatings.size());
        assertTrue(actualRatings.containsAll(expectedRatings));
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }
    
    /**
     * 测试 3：评分分数低于 1，应抛出 IllegalArgumentException (Exception Test 1)
     */
    @Test
    void createRating_shouldThrowExceptionWhenScoreIsTooLow() {
        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            ratingService.createRating(1L, 0);
        });

        String expectedMessage = "评分必须在 1 到 10 之间.";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
        // Verify: 确保没有调用任何 Repository 方法
        verify(movieRepository, never()).findById(anyLong());
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    /**
     * 测试 4：找不到电影 ID，应抛出 IllegalArgumentException (Exception Test 2)
     */
    @Test
    void createRating_shouldThrowExceptionWhenMovieNotFound() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            ratingService.createRating(999L, 5);
        });

        String expectedMessage = "找不到 ID 为 999 的电影.";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
        // Verify: 确保只调用了 findById
        verify(movieRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).save(any(Rating.class));
    }
}