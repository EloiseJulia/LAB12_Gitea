package com.example.Movie.dto;

import jakarta.validation.constraints.*;

public class AddRatingRequest {

    @NotNull(message = "Movie ID is required")
    private Long movieId;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Stars are required")
    @Min(value = 1, message = "Stars must be at least 1")
    @Max(value = 5, message = "Stars must be at most 5")
    private Integer stars;

    @Size(max = 500, message = "Comment must not exceed 500 characters")
    private String comment;

    // Default constructor
    public AddRatingRequest() {
    }

    // All arguments constructor
    public AddRatingRequest(Long movieId, Long userId, Integer stars, String comment) {
        this.movieId = movieId;
        this.userId = userId;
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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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