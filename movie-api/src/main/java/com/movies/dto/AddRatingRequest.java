package com.movies.dto;

import jakarta.validation.constraints.*;

public class AddRatingRequest {
    
    @NotNull(message = "Movie ID is required")
    private Long movieId;
    
    @NotBlank(message = "Username is required")
    @Size(min = 2, max = 50, message = "Username must be between 2 and 50 characters")
    private String userName;
    
    @NotNull(message = "Rating stars are required")
    @Min(value = 1, message = "Rating must be at least 1 star")
    @Max(value = 5, message = "Rating must be at most 5 stars")
    private Integer stars;
    
    @Size(max = 500, message = "Comment must not exceed 500 characters")
    private String comment;
    
    // Constructors
    public AddRatingRequest() {
    }
    
    public AddRatingRequest(Long movieId, String userName, Integer stars, String comment) {
        this.movieId = movieId;
        this.userName = userName;
        this.stars = stars;
        this.comment = comment;
    }
    
    // Getters and Setters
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
    
    @Override
    public String toString() {
        return "AddRatingRequest{" +
                "movieId=" + movieId +
                ", userName='" + userName + '\'' +
                ", stars=" + stars +
                ", comment='" + comment + '\'' +
                '}';
    }
}