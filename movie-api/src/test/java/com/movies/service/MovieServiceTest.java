package com.movies.service;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository repository;

    @InjectMocks
    private MovieService service;

    // Test 1: 测试获取列表
    @Test
    void shouldReturnAllMovies() {
        // 模拟仓库返回 Entity
        when(repository.findAll()).thenReturn(List.of(new Movie("Inception", "Nolan", 2010, "Sci-Fi")));
        
        // 调用 Service，期望返回 DTO
        List<MovieResponse> movies = service.getAllMovies();
        
        assertEquals(1, movies.size());
        assertEquals("Inception", movies.get(0).getTitle());
    }

    // Test 2: 测试添加电影
    @Test
    void shouldAddMovie() {
        Movie movie = new Movie("Dune", "Villeneuve", 2021, "Sci-Fi");
        // 模拟保存后返回带 ID 的 Entity
        Movie savedMovie = new Movie("Dune", "Villeneuve", 2021, "Sci-Fi");
        savedMovie.setId(1L);
        
        when(repository.save(any(Movie.class))).thenReturn(savedMovie);
        
        MovieResponse response = service.addMovie(movie);
        
        assertNotNull(response);
        assertEquals("Dune", response.getTitle());
    }

    // Test 3: 测试异常
    @Test
    void shouldThrowExceptionWhenMovieNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(MovieNotFoundException.class, () -> service.getMovieResponseById(99L));
    }
}