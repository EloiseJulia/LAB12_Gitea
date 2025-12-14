package com.movie.controller;

import com.movie.model.Movie;
import com.movie.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class MovieControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private MovieRepository movieRepository;
    
    private Long movieId1;
    private Long movieId2;
    
    @BeforeEach
    void setUp() {
        // 清空数据库
        movieRepository.deleteAll();
        
        // 创建测试电影并保存
        Movie movie1 = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        Movie movie2 = new Movie("The Godfather", "Francis Ford Coppola", 1972, "Drama");
        
        Movie savedMovie1 = movieRepository.save(movie1);
        Movie savedMovie2 = movieRepository.save(movie2);
        
        // 动态获取ID
        movieId1 = savedMovie1.getId();
        movieId2 = savedMovie2.getId();
    }
    
    @Test
    void getAllMovies_ShouldReturnAllMovies() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Inception"))
                .andExpect(jsonPath("$[1].title").value("The Godfather"));
    }
    
    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() throws Exception {
        // Act & Assert - 使用动态获取的ID
        mockMvc.perform(get("/api/movies/{id}", movieId1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.director").value("Christopher Nolan"))
                .andExpect(jsonPath("$.releaseYear").value(2010))
                .andExpect(jsonPath("$.genre").value("Sci-Fi"));
    }
    
    @Test
    void getMovieById_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // 使用不存在的ID
        long nonExistentId = 999L;
        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}", nonExistentId))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void getMoviesByGenre_ShouldReturnFilteredMovies() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies")
                .param("genre", "Sci-Fi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].genre").value("Sci-Fi"))
                .andExpect(jsonPath("$[0].title").value("Inception"));
    }
}