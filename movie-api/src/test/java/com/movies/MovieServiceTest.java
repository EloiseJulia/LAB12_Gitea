package com.movies;

import com.movies.dto.MovieResponse;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository; // 1. 引入 RatingRepository
import com.movies.service.MovieService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    // 2. [新增] 必须 Mock 这个，否则 Service 里调用它时会报空指针！
    @Mock
    private RatingRepository ratingRepository; 

    @InjectMocks
    private MovieService movieService;

    @Test
    void shouldReturnAllMovies() {
        // Arrange
        Movie m1 = new Movie("Inception", "Nolan", 2010, "Sci-Fi");
        Movie m2 = new Movie("Matrix", "Wachowski", 1999, "Sci-Fi");
        
        // 模拟 movieRepository 的行为
        when(movieRepository.findAll()).thenReturn(Arrays.asList(m1, m2));
        
        // 注意：我们不需要模拟 ratingRepository.findByMovieId(...)
        // 因为 Mockito 对返回 List 的方法，默认会自动返回空 List []，这正是我们想要的（假设没有评分）

        // Act
        List<MovieResponse> result = movieService.getAllMovies();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Inception", result.get(0).getTitle());
    }
}