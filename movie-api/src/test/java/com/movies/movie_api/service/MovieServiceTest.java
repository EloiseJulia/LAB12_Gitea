package com.movies.movie_api.service;

import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.repository.MovieRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension; // 确保这个 import 存在

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

/**
 * 使用 @ExtendWith 确保 Mockito 注解生效，自动初始化 Mock 和 InjectMocks
 */
@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    // 1. Mock the dependency (Repository)
    @Mock
    private MovieRepository movieRepository;

    // 2. Inject the Mocks into the Service instance
    @InjectMocks
    private MovieService movieService;

    // 单元测试 1: 测试 createMovie 方法
    @Test
    @DisplayName("createMovie should save the movie and return the saved entity")
    void createMovie_shouldSaveAndReturnMovie() {
        // ARRANGE: 输入对象
        Movie inputMovie = new Movie("Inception", 2010);
        // ARRANGE: 期望返回对象 (带 ID)
        Movie savedMovie = new Movie(1L, "Inception", 2010);

        // STUB: 当 save 被调用时，返回 savedMovie
        when(movieRepository.save(any(Movie.class))).thenReturn(savedMovie);

        // ACT: 调用服务方法
        Movie result = movieService.createMovie(inputMovie);

        // ASSERT: 验证结果
        assertEquals(1L, result.getId());
        assertEquals("Inception", result.getTitle());
        
        // VERIFY: 验证 save 被调用了一次
        verify(movieRepository, times(1)).save(any(Movie.class));
    }

    // 单元测试 2: 测试 getAllMovies 方法
    @Test
    @DisplayName("getAllMovies should return a list of movies")
    void getAllMovies_shouldReturnList() {
        // ARRANGE: 准备模拟数据
        Movie movie1 = new Movie(1L, "The Matrix", 1999);
        Movie movie2 = new Movie(2L, "Dune", 2021);
        List<Movie> mockList = List.of(movie1, movie2);

        // STUB: 当 findAll 被调用时，返回模拟列表
        when(movieRepository.findAll()).thenReturn(mockList);

        // ACT: 调用服务方法
        List<Movie> result = movieService.getAllMovies();

        // ASSERT: 验证结果 (失败点 1 修正)
        assertEquals(2, result.size()); 
        assertEquals("The Matrix", result.get(0).getTitle());
        
        // VERIFY: 验证 findAll 被调用了一次
        verify(movieRepository, times(1)).findAll();
    }
    
    // 单元测试 3: 测试 getMovieById 方法
    @Test
    @DisplayName("getMovieById should return the movie if found")
    void getMovieById_shouldReturnMovie() {
        // ARRANGE
        Long id = 1L;
        Movie mockMovie = new Movie(id, "Pulp Fiction", 1994);
        
        // STUB: 当 findById 被调用时，返回带有模拟电影的 Optional
        when(movieRepository.findById(id)).thenReturn(Optional.of(mockMovie));
        
        // ACT
        Optional<Movie> result = movieService.getMovieById(id);
        
        // ASSERT (失败点 2 修正)
        assertTrue(result.isPresent());
        assertEquals("Pulp Fiction", result.get().getTitle());
        
        // VERIFY
        verify(movieRepository, times(1)).findById(id);
    }
}