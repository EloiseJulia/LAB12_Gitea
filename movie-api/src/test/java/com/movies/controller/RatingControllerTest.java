package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.service.RatingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@WebMvcTest(RatingController.class)
class RatingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private RatingService ratingService;

    private RatingResponse rating1;
    private RatingResponse rating2;

    @BeforeEach
    void setUp() {
        rating1 = new RatingResponse(
            1L, "Alice", 5, 
            "Amazing movie!", 
            LocalDateTime.of(2024, 1, 1, 10, 30)
        );
        
        rating2 = new RatingResponse(
            2L, "Bob", 3, 
            "Good but confusing", 
            LocalDateTime.of(2024, 1, 2, 14, 45)
        );
    }

    @Test
    void addRating_WithValidRequest_ShouldReturnCreated() throws Exception {
        // Arrange
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("Charlie");
        request.setStars(4);
        request.setComment("Great cinematography");

        RatingResponse response = new RatingResponse(
            3L, "Charlie", 4, 
            "Great cinematography", 
            LocalDateTime.now()
        );

        when(ratingService.addRating(any(AddRatingRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(3)))
                .andExpect(jsonPath("$.userName", is("Charlie")))
                .andExpect(jsonPath("$.stars", is(4)))
                .andExpect(jsonPath("$.comment", is("Great cinematography")))
                .andExpect(jsonPath("$.createdAt").exists());
        
        verify(ratingService, times(1)).addRating(any(AddRatingRequest.class));
    }

    @Test
    void addRating_WithInvalidRequest_ShouldReturnBadRequest() throws Exception {
        // Arrange - 创建无效的请求（缺少userName）
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        // 不设置userName，使其为空
        request.setStars(6); // 超过最大值5，也是无效的

        // Act & Assert - 验证注解会拦截并返回400
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Validation Failed")));
        
        // 验证服务层没有被调用
        verify(ratingService, never()).addRating(any());
    }

    @Test
    void addRating_WithStarsOutOfRange_ShouldReturnBadRequest() throws Exception {
        // Arrange - 星星值为0，小于最小值1
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("Charlie");
        request.setStars(0); // 无效值
        request.setComment("Test");

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
        
        verify(ratingService, never()).addRating(any());
    }

    @Test
    void addRating_WithNullMovieId_ShouldReturnBadRequest() throws Exception {
        // Arrange - movieId为null
        AddRatingRequest request = new AddRatingRequest();
        // request.setMovieId(null); // 默认就是null
        request.setUserName("Charlie");
        request.setStars(3);
        request.setComment("Test");

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
        
        verify(ratingService, never()).addRating(any());
    }

    @Test
    void addRating_WithCommentTooLong_ShouldReturnBadRequest() throws Exception {
        // Arrange - 评论超过500字符
        String longComment = "a".repeat(501); // 501个字符，超过500限制
        
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("Charlie");
        request.setStars(3);
        request.setComment(longComment);

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
        
        verify(ratingService, never()).addRating(any());
    }

    @Test
    void addRating_WithNegativeMovieId_ShouldReturnBadRequest() throws Exception {
        // Arrange - 负的movieId
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(-1L);
        request.setUserName("Charlie");
        request.setStars(3);
        request.setComment("Test");

        // Act & Assert - 现在应该被@Positive注解拦截，返回400
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Validation Failed")));
        
        // 验证服务层没有被调用
        verify(ratingService, never()).addRating(any());
    }

    @Test
    void addRating_WithZeroMovieId_ShouldReturnBadRequest() throws Exception {
        // Arrange - movieId为0
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(0L);
        request.setUserName("Charlie");
        request.setStars(3);
        request.setComment("Test");

        // Act & Assert - 现在应该被@Positive注解拦截，返回400
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Validation Failed")));
        
        // 验证服务层没有被调用
        verify(ratingService, never()).addRating(any());
    }

    @Test
    void getRatingsByMovie_WithValidMovieId_ShouldReturnRatings() throws Exception {
        // Arrange
        List<RatingResponse> ratings = Arrays.asList(rating1, rating2);
        when(ratingService.getRatingsByMovieId(1L)).thenReturn(ratings);

        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].userName", is("Alice")))
                .andExpect(jsonPath("$[0].stars", is(5)))
                .andExpect(jsonPath("$[0].comment", is("Amazing movie!")))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].userName", is("Bob")))
                .andExpect(jsonPath("$[1].stars", is(3)));
        
        verify(ratingService, times(1)).getRatingsByMovieId(1L);
    }

    @Test
    void getRatingsByMovie_WithNonExistingMovieId_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(ratingService.getRatingsByMovieId(99L)).thenThrow(
            new com.movies.exception.MovieNotFoundException(99L)
        );

        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/99")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", is("Movie with id 99 not found")));
        
        verify(ratingService, times(1)).getRatingsByMovieId(99L);
    }

    @Test
    void getRatingsByMovie_WithNoRatings_ShouldReturnEmptyList() throws Exception {
        // Arrange
        when(ratingService.getRatingsByMovieId(2L)).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/2")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        
        verify(ratingService, times(1)).getRatingsByMovieId(2L);
    }

    @Test
    void getRatingsByMovie_WithInvalidStringId_ShouldReturnBadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/abc")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", containsString("Invalid value 'abc'")));
    }

    @Test
    void getRatingsByMovie_WithNegativeId_ShouldReturnBadRequest() throws Exception {
        // Arrange
        when(ratingService.getRatingsByMovieId(-1L)).thenThrow(
            new IllegalArgumentException("Movie ID must be a positive number")
        );

        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/-1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", is("Movie ID must be a positive number")));
        
        verify(ratingService, times(1)).getRatingsByMovieId(-1L);
    }

    @Test
    void getRatingsByMovie_WithSpecialCharacters_ShouldReturnBadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/123-abc")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")));
    }

    @Test
    void addRating_WithEmptyUserName_ShouldReturnBadRequest() throws Exception {
        // Arrange - 用户名为空字符串
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName(""); // 空字符串
        request.setStars(3);
        request.setComment("Test");

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
        
        verify(ratingService, never()).addRating(any());
    }

    @Test
    void addRating_WithUserNameTooShort_ShouldReturnBadRequest() throws Exception {
        // Arrange - 用户名太短（1个字符）
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("A"); // 1个字符，小于最小值2
        request.setStars(3);
        request.setComment("Test");

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
        
        verify(ratingService, never()).addRating(any());
    }

    @Test
    void addRating_WithUserNameTooLong_ShouldReturnBadRequest() throws Exception {
        // Arrange - 用户名太长（51个字符）
        String longUserName = "A".repeat(51); // 51个字符，超过最大值50
        
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName(longUserName);
        request.setStars(3);
        request.setComment("Test");

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
        
        verify(ratingService, never()).addRating(any());
    }

    @Test
    void addRating_WithNullStars_ShouldReturnBadRequest() throws Exception {
        // Arrange - stars为null
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("Charlie");
        // request.setStars(null); // 默认就是null
        request.setComment("Test");

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
        
        verify(ratingService, never()).addRating(any());
    }

    @Test
    void getRatingsByMovie_WithZeroId_ShouldReturnBadRequest() throws Exception {
        // Arrange
        when(ratingService.getRatingsByMovieId(0L)).thenThrow(
            new IllegalArgumentException("Movie ID must be a positive number")
        );

        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/0")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", is("Movie ID must be a positive number")));
        
        verify(ratingService, times(1)).getRatingsByMovieId(0L);
    }
}