package com.movies.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DTO Tests")
class DtoTest {

    // ========== AuthRequest Tests ==========
    @Test
    @DisplayName("AuthRequest - should create with constructor")
    void authRequest_Constructor() {
        AuthRequest request = new AuthRequest("testuser", "password123");
        
        assertEquals("testuser", request.getUsername());
        assertEquals("password123", request.getPassword());
    }

    @Test
    @DisplayName("AuthRequest - should set and get username")
    void authRequest_SetGetUsername() {
        AuthRequest request = new AuthRequest();
        request.setUsername("newuser");
        
        assertEquals("newuser", request.getUsername());
    }

    @Test
    @DisplayName("AuthRequest - should set and get password")
    void authRequest_SetGetPassword() {
        AuthRequest request = new AuthRequest();
        request.setPassword("newpassword");
        
        assertEquals("newpassword", request.getPassword());
    }

    // ========== AuthResponse Tests ==========
    @Test
    @DisplayName("AuthResponse - should create with constructor")
    void authResponse_Constructor() {
        AuthResponse response = new AuthResponse("token123", "testuser", "Success");
        
        assertEquals("token123", response.getToken());
        assertEquals("testuser", response.getUsername());
        assertEquals("Success", response.getMessage());
    }

    @Test
    @DisplayName("AuthResponse - should set and get token")
    void authResponse_SetGetToken() {
        AuthResponse response = new AuthResponse();
        response.setToken("mytoken");
        
        assertEquals("mytoken", response.getToken());
    }

    @Test
    @DisplayName("AuthResponse - should set and get username")
    void authResponse_SetGetUsername() {
        AuthResponse response = new AuthResponse();
        response.setUsername("user1");
        
        assertEquals("user1", response.getUsername());
    }

    @Test
    @DisplayName("AuthResponse - should set and get message")
    void authResponse_SetGetMessage() {
        AuthResponse response = new AuthResponse();
        response.setMessage("Login successful");
        
        assertEquals("Login successful", response.getMessage());
    }

    // ========== AddRatingRequest Tests ==========
    @Test
    @DisplayName("AddRatingRequest - should create with constructor")
    void addRatingRequest_Constructor() {
        AddRatingRequest request = new AddRatingRequest(1L, "user1", 5, "Great movie!");
        
        assertEquals(1L, request.getMovieId());
        assertEquals("user1", request.getUserName());
        assertEquals(5, request.getStars());
        assertEquals("Great movie!", request.getComment());
    }

    @Test
    @DisplayName("AddRatingRequest - should set and get movieId")
    void addRatingRequest_SetGetMovieId() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(10L);
        
        assertEquals(10L, request.getMovieId());
    }

    @Test
    @DisplayName("AddRatingRequest - should set and get userName")
    void addRatingRequest_SetGetUserName() {
        AddRatingRequest request = new AddRatingRequest();
        request.setUserName("testuser");
        
        assertEquals("testuser", request.getUserName());
    }

    @Test
    @DisplayName("AddRatingRequest - should set and get stars")
    void addRatingRequest_SetGetStars() {
        AddRatingRequest request = new AddRatingRequest();
        request.setStars(4);
        
        assertEquals(4, request.getStars());
    }

    @Test
    @DisplayName("AddRatingRequest - should set and get comment")
    void addRatingRequest_SetGetComment() {
        AddRatingRequest request = new AddRatingRequest();
        request.setComment("Nice!");
        
        assertEquals("Nice!", request.getComment());
    }

    // ========== MovieResponse Tests ==========
    @Test
    @DisplayName("MovieResponse - should set and get all fields")
    void movieResponse_SetGetFields() {
        MovieResponse response = new MovieResponse();
        response.setId(1L);
        response.setTitle("Inception");
        response.setDirector("Christopher Nolan");
        response.setReleaseYear(2010);
        response.setGenre("Sci-Fi");
        response.setAverageRating(4.5);
        response.setTotalRatings(100);
        
        assertEquals(1L, response.getId());
        assertEquals("Inception", response.getTitle());
        assertEquals("Christopher Nolan", response.getDirector());
        assertEquals(2010, response.getReleaseYear());
        assertEquals("Sci-Fi", response.getGenre());
        assertEquals(4.5, response.getAverageRating());
        assertEquals(100, response.getTotalRatings());
    }

    // ========== RatingResponse Tests ==========
    @Test
    @DisplayName("RatingResponse - should create with default constructor")
    void ratingResponse_DefaultConstructor() {
        RatingResponse response = new RatingResponse();
        assertNotNull(response);
    }

    @Test
    @DisplayName("RatingResponse - should create with full constructor")
    void ratingResponse_FullConstructor() {
        LocalDateTime now = LocalDateTime.now();
        RatingResponse response = new RatingResponse(1L, "user1", 5, "Great!", now);
        
        assertEquals(1L, response.getId());
        assertEquals("user1", response.getUserName());
        assertEquals(5, response.getStars());
        assertEquals("Great!", response.getComment());
        assertEquals(now, response.getCreatedAt());
    }

    @Test
    @DisplayName("RatingResponse - should set and get all fields")
    void ratingResponse_SetGetFields() {
        RatingResponse response = new RatingResponse();
        LocalDateTime now = LocalDateTime.now();
        
        response.setId(1L);
        response.setUserName("user1");
        response.setStars(5);
        response.setComment("Awesome!");
        response.setCreatedAt(now);
        
        assertEquals(1L, response.getId());
        assertEquals("user1", response.getUserName());
        assertEquals(5, response.getStars());
        assertEquals("Awesome!", response.getComment());
        assertEquals(now, response.getCreatedAt());
    }
}
