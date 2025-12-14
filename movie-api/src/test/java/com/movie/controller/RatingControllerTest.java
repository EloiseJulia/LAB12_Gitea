package com.movie.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movie.dto.AddRatingRequest;
import com.movie.model.Movie;
import com.movie.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class RatingControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private MovieRepository movieRepository;
    
    private Long existingMovieId;
    private Long nonExistentMovieId = 999L;
    
    @BeforeEach
    void setUp() {
        // 清空数据库
        movieRepository.deleteAll();
        
        // 创建测试电影
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        Movie savedMovie = movieRepository.save(movie);
        
        // 动态获取ID
        existingMovieId = savedMovie.getId();
    }
    
    @Test
    void addRating_WithValidRequest_ShouldCreateRating() throws Exception {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(existingMovieId);  // 使用动态ID
        request.setUserName("TestUser");
        request.setStars(5);
        request.setComment("Excellent movie!");
        
        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userName").value("TestUser"))
                .andExpect(jsonPath("$.stars").value(5))
                .andExpect(jsonPath("$.comment").value("Excellent movie!"))
                .andExpect(jsonPath("$.movieId").value(existingMovieId))
                .andExpect(jsonPath("$.movieTitle").value("Inception"));
    }
    
    @Test
    void addRating_WithNonExistentMovie_ShouldReturnNotFound() throws Exception {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(nonExistentMovieId);  // 使用不存在的ID
        request.setUserName("TestUser");
        request.setStars(5);
        
        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void getRatingsByMovie_ShouldReturnRatings() throws Exception {
        // First add a rating
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(existingMovieId);  // 使用动态ID
        request.setUserName("User1");
        request.setStars(4);
        request.setComment("Good movie");
        
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
        
        // Then get ratings
        mockMvc.perform(get("/api/ratings/movie/{movieId}", existingMovieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userName").value("User1"))
                .andExpect(jsonPath("$[0].stars").value(4))
                .andExpect(jsonPath("$[0].comment").value("Good movie"));
    }
    
    @Test
    void getRatingsByMovie_WithNoRatings_ShouldReturnEmptyList() throws Exception {
        // 创建一个新电影，确保没有评分
        Movie newMovie = new Movie("New Movie", "Director", 2024, "Action");
        Movie savedNewMovie = movieRepository.save(newMovie);
        
        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/{movieId}", savedNewMovie.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
    
    @Test
    void getRatingsByMovie_WithNonExistentMovie_ShouldReturnNotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/{movieId}", nonExistentMovieId))
                .andExpect(status().isNotFound());
    }
}