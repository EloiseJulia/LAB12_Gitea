package com.movies.dto;

import jakarta.validation.constraints.*;

public class AddRatingRequest {
    
    @NotNull(message = "Movie ID is required")
    private Long movieId;
    
    @NotBlank(message = "User name is required")
    @Size(min = 2, max = 50, message = "User name must be between 2 and 50 characters")
    private String userName;
    
    @NotNull(message = "Stars rating is required")
    @Min(value = 1, message = "Stars rating must be at least 1")
    @Max(value = 5, message = "Stars rating must not exceed 5")
    private Integer stars;
    
    @Size(max = 500, message = "Comment must not exceed 500 characters")
    private String comment;
    
    // No-arg constructor
    public AddRatingRequest() {
    }
    
    // Constructor with all parameters
    public AddRatingRequest(Long movieId, String userName, Integer stars, String comment) {
        this.movieId = movieId;
        this.userName = userName;
        this.stars = stars;
        this.comment = comment;
    }
    
    // Getters and setters
    public Long getMovieId() {
        return movieId;
    }
    
    public void setMovieId(Long movieId) {
        this.movieId = movieId;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public Integer getStars() {
        return stars;
    }
    
    public void setStars(Integer stars) {
        this.stars = stars;
    }
    
    public String getComment() {
        return comment;
    }
    
    public void setComment(String comment) {
        this.comment = comment;
    }
}

