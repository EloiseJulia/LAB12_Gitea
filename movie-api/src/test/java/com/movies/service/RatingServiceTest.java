package com.movies.service;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RatingService 单元测试")
class RatingServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingService ratingService;

    private Movie testMovie;
    private Rating testRating;
    private AddRatingRequest testRequest;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Inception");

        testRating = new Rating();
        testRating.setId(1L);
        testRating.setMovie(testMovie);
        testRating.setUserName("John Doe");
        testRating.setStars(5);
        testRating.setComment("Amazing movie!");
        testRating.setCreatedAt(LocalDateTime.of(2024, 1, 1, 10, 0));

        testRequest = new AddRatingRequest();
        testRequest.setMovieId(1L);
        testRequest.setUserName("Jane Smith");
        testRequest.setStars(4);
        testRequest.setComment("Good movie!");
    }

    @Test
    @DisplayName("添加有效评分 - 应成功创建并返回评分")
    void addRating_WithValidRequest_ShouldCreateAndReturnRating() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        // 捕获传入save方法的Rating对象
        ArgumentCaptor<Rating> ratingCaptor = ArgumentCaptor.forClass(Rating.class);

        // Act
        RatingResponse result = ratingService.addRating(testRequest);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Doe", result.getUserName());
        assertEquals(5, result.getStars());
        assertEquals("Amazing movie!", result.getComment());

        // 验证repository调用
        verify(movieRepository, times(1)).findById(1L);
        verify(ratingRepository, times(1)).save(ratingCaptor.capture());

        // 验证保存的Rating对象
        Rating savedRating = ratingCaptor.getValue();
        assertEquals(testMovie, savedRating.getMovie());
        assertEquals("Jane Smith", savedRating.getUserName());
        assertEquals(4, savedRating.getStars());
        assertEquals("Good movie!", savedRating.getComment());
        assertNotNull(savedRating.getCreatedAt());
    }

    @Test
    @DisplayName("添加评分到不存在的电影 - 应抛出MovieNotFoundException")
    void addRating_WithInvalidMovieId_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());
        testRequest.setMovieId(999L);

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
                MovieNotFoundException.class,
                () -> ratingService.addRating(testRequest));

        assertEquals("Movie with id 999 not found", exception.getMessage());
        verify(movieRepository, times(1)).findById(999L);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    @DisplayName("获取电影的所有评分 - 应返回评分列表")
    void getRatingsByMovieId_WithValidMovie_ShouldReturnRatingList() {
        // Arrange
        Rating rating2 = new Rating();
        rating2.setId(2L);
        rating2.setUserName("Alice");
        rating2.setStars(3);
        rating2.setComment("Not bad");

        List<Rating> ratings = Arrays.asList(testRating, rating2);

        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(ratings);

        // Act
        List<RatingResponse> results = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(results);
        assertEquals(2, results.size());

        RatingResponse firstRating = results.get(0);
        assertEquals(1L, firstRating.getId());
        assertEquals("John Doe", firstRating.getUserName());
        assertEquals(5, firstRating.getStars());

        RatingResponse secondRating = results.get(1);
        assertEquals(2L, secondRating.getId());
        assertEquals("Alice", secondRating.getUserName());
        assertEquals(3, secondRating.getStars());

        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("获取不存在电影的评分 - 应抛出MovieNotFoundException")
    void getRatingsByMovieId_WithInvalidMovie_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
                MovieNotFoundException.class,
                () -> ratingService.getRatingsByMovieId(999L));

        assertEquals("Movie with id 999 not found", exception.getMessage());
        verify(movieRepository, times(1)).existsById(999L);
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }

    @Test
    @DisplayName("获取电影的评分 - 电影无评分时返回空列表")
    void getRatingsByMovieId_WithNoRatings_ShouldReturnEmptyList() {
        // Arrange
        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L)).thenReturn(Arrays.asList());

        // Act
        List<RatingResponse> results = ratingService.getRatingsByMovieId(1L);

        // Assert
        assertNotNull(results);
        assertTrue(results.isEmpty());
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("将Rating实体转换为RatingResponse - 正确转换所有字段")
    void convertToResponse_ShouldConvertAllFieldsCorrectly() {
        // Arrange
        LocalDateTime fixedTime = LocalDateTime.of(2024, 1, 1, 10, 0);
        testRating.setCreatedAt(fixedTime);

        // Act
        RatingResponse result = ratingService.convertToResponse(testRating);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Doe", result.getUserName());
        assertEquals(5, result.getStars());
        assertEquals("Amazing movie!", result.getComment());
        assertEquals(fixedTime, result.getCreatedAt());
    }

    @Test
    @DisplayName("添加评分 - 验证时间戳自动设置")
    void addRating_ShouldSetCreatedAtTimestamp() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        ArgumentCaptor<Rating> ratingCaptor = ArgumentCaptor.forClass(Rating.class);
        when(ratingRepository.save(ratingCaptor.capture())).thenReturn(testRating);

        // Act
        ratingService.addRating(testRequest);

        // Assert
        Rating savedRating = ratingCaptor.getValue();
        assertNotNull(savedRating.getCreatedAt());
        assertTrue(savedRating.getCreatedAt().isBefore(LocalDateTime.now().plusSeconds(1)));
        assertTrue(savedRating.getCreatedAt().isAfter(LocalDateTime.now().minusSeconds(1)));
    }
}