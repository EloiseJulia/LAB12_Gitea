package com.movies.service;

import com.movies.dto.MovieResponse;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private MovieService movieService;

    // --- 测试 getAllMovies ---
    @Test
    void shouldReturnAllMovies() {
        // 1. 准备数据 (Arrange)
        Movie movie1 = new Movie();
        movie1.setId(1L);
        movie1.setTitle("Inception");
        movie1.setRatings(new ArrayList<>()); // 防止空指针

        Movie movie2 = new Movie();
        movie2.setId(2L);
        movie2.setTitle("Interstellar");
        movie2.setRatings(new ArrayList<>());

        when(movieRepository.findAll()).thenReturn(Arrays.asList(movie1, movie2));

        // 2. 执行方法 (Act)
        List<MovieResponse> result = movieService.getAllMovies();

        // 3. 验证结果 (Assert)
        assertEquals(2, result.size());
        assertEquals("Inception", result.get(0).getTitle());
        verify(movieRepository, times(1)).findAll();
    }

    // --- 测试 getMovieById ---
    @Test
    void shouldReturnMovie_WhenIdExists() {
        // Arrange
        Movie movie = new Movie();
        movie.setId(1L);
        movie.setTitle("Titanic");
        movie.setRatings(new ArrayList<>());

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        // Act
        MovieResponse response = movieService.getMovieById(1L);

        // Assert
        assertNotNull(response);
        assertEquals("Titanic", response.getTitle());
    }

    @Test
    void shouldThrowException_WhenIdDoesNotExist() {
        // Arrange
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert (断言会抛出异常)
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(99L);
        });
    }

    // --- 测试 getAverageRating ---
    @Test
    void shouldCalculateAverageRatingCorrectly() {
        // Arrange
        Long movieId = 1L;
        when(movieRepository.existsById(movieId)).thenReturn(true);

        Rating r1 = new Rating(); r1.setStars(5);
        Rating r2 = new Rating(); r2.setStars(3);
        List<Rating> ratings = Arrays.asList(r1, r2);

        when(ratingRepository.findByMovieId(movieId)).thenReturn(ratings);

        // Act
        Double avg = movieService.getAverageRating(movieId);

        // Assert
        // (5 + 3) / 2 = 4.0
        assertEquals(4.0, avg);
    }

    @Test
    void shouldReturnNullAverage_WhenNoRatings() {
        // Arrange
        Long movieId = 1L;
        when(movieRepository.existsById(movieId)).thenReturn(true);
        when(ratingRepository.findByMovieId(movieId)).thenReturn(new ArrayList<>());

        // Act
        Double avg = movieService.getAverageRating(movieId);

        // Assert
        assertNull(avg);
    }
}
