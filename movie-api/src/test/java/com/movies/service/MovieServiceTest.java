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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovieService 单元测试")
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    private Movie testMovie;
    private Rating testRating;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("Inception");
        testMovie.setDirector("Christopher Nolan");
        testMovie.setReleaseYear(2010);
        testMovie.setGenre("Sci-Fi");

        testRating = new Rating();
        testRating.setId(1L);
        testRating.setMovie(testMovie);
        testRating.setUserName("John Doe");
        testRating.setStars(5);
        testRating.setComment("Amazing movie!");
        testRating.setCreatedAt(LocalDateTime.now());

        testMovie.setRatings(Arrays.asList(testRating));
    }

    @Test
    @DisplayName("通过有效ID获取电影 - 应返回电影详情")
    void getMovieById_WithValidId_ShouldReturnMovie() {
        // Arrange
        when(movieRepository.findById(1L)).thenReturn(Optional.of(testMovie));

        // Act
        MovieResponse result = movieService.getMovieById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Inception", result.getTitle());
        assertEquals("Christopher Nolan", result.getDirector());
        assertEquals(2010, result.getReleaseYear());
        assertEquals("Sci-Fi", result.getGenre());
        assertEquals(5.0, result.getAverageRating());
        assertEquals(1, result.getTotalRatings());

        verify(movieRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("通过无效ID获取电影 - 应抛出MovieNotFoundException")
    void getMovieById_WithInvalidId_ShouldThrowException() {
        // Arrange
        when(movieRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
                MovieNotFoundException.class,
                () -> movieService.getMovieById(999L));

        assertEquals("Movie with id 999 not found", exception.getMessage());
        verify(movieRepository, times(1)).findById(999L);
    }

    @Test
    @DisplayName("获取所有电影 - 应返回电影列表")
    void getAllMovies_ShouldReturnMovieList() {
        // Arrange
        Movie movie2 = new Movie();
        movie2.setId(2L);
        movie2.setTitle("The Godfather");
        movie2.setDirector("Francis Ford Coppola");
        movie2.setReleaseYear(1972);
        movie2.setGenre("Drama");

        List<Movie> movies = Arrays.asList(testMovie, movie2);
        when(movieRepository.findAll()).thenReturn(movies);

        // Act
        List<MovieResponse> results = movieService.getAllMovies();

        // Assert
        assertNotNull(results);
        assertEquals(2, results.size());

        MovieResponse firstMovie = results.get(0);
        assertEquals("Inception", firstMovie.getTitle());
        assertEquals(5.0, firstMovie.getAverageRating());

        MovieResponse secondMovie = results.get(1);
        assertEquals("The Godfather", secondMovie.getTitle());
        assertNull(secondMovie.getAverageRating()); // 无评分

        verify(movieRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("计算电影平均评分 - 有多个评分")
    void getAverageRating_WithMultipleRatings_ShouldCalculateAverage() {
        // Arrange
        Rating rating2 = new Rating();
        rating2.setStars(3);

        Rating rating3 = new Rating();
        rating3.setStars(4);

        testMovie.setRatings(Arrays.asList(testRating, rating2, rating3));

        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L))
                .thenReturn(testMovie.getRatings());

        // Act
        Double average = movieService.getAverageRating(1L);

        // Assert
        assertNotNull(average);
        assertEquals(4.0, average); // (5+3+4)/3 = 4.0

        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("计算电影平均评分 - 无评分时返回null")
    void getAverageRating_WithNoRatings_ShouldReturnNull() {
        // Arrange
        testMovie.setRatings(Arrays.asList());

        when(movieRepository.existsById(1L)).thenReturn(true);
        when(ratingRepository.findByMovieId(1L))
                .thenReturn(testMovie.getRatings());

        // Act
        Double average = movieService.getAverageRating(1L);

        // Assert
        assertNull(average);
        verify(movieRepository, times(1)).existsById(1L);
        verify(ratingRepository, times(1)).findByMovieId(1L);
    }

    @Test
    @DisplayName("计算电影平均评分 - 电影不存在时抛出异常")
    void getAverageRating_MovieNotFound_ShouldThrowException() {
        // Arrange
        when(movieRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        MovieNotFoundException exception = assertThrows(
                MovieNotFoundException.class,
                () -> movieService.getAverageRating(999L));

        assertEquals("Movie with id 999 not found", exception.getMessage());
        verify(movieRepository, times(1)).existsById(999L);
        verify(ratingRepository, never()).findByMovieId(anyLong());
    }

    @Test
    @DisplayName("将Movie实体转换为MovieResponse - 包含评分")
    void convertToResponse_WithRatings_ShouldIncludeAverageAndCount() {
        // Arrange
        // 使用@BeforeEach中设置的testMovie

        // Act
        MovieResponse result = movieService.convertToResponse(testMovie);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Inception", result.getTitle());
        assertEquals(5.0, result.getAverageRating());
        assertEquals(1, result.getTotalRatings());
    }

    @Test
    @DisplayName("将Movie实体转换为MovieResponse - 无评分")
    void convertToResponse_WithoutRatings_ShouldHandleNullValues() {
        // Arrange
        testMovie.setRatings(Arrays.asList());

        // Act
        MovieResponse result = movieService.convertToResponse(testMovie);

        // Assert
        assertNotNull(result);
        assertNull(result.getAverageRating());
        assertEquals(0, result.getTotalRatings());
    }
}