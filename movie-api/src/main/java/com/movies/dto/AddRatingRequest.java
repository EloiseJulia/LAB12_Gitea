package com.movies.dto;

import jakarta.validation.constraints.*;

public class AddRatingRequest {

    // --- Constants (No Magic Numbers!) ---
    private static final int MIN_STARS = 1;
    private static final int MAX_STARS = 5;
    private static final int MIN_USERNAME_LEN = 2;
    private static final int MAX_USERNAME_LEN = 50;
    private static final int MAX_COMMENT_LEN = 500;

    @NotNull(message = "Movie ID is required")
    private Long movieId;

    @NotBlank(message = "User name is required")
    @Size(min = MIN_USERNAME_LEN, max = MAX_USERNAME_LEN, 
          message = "User name must be between 2 and 50 characters")
    private String userName;

    @NotNull(message = "Stars are required")
    @Min(value = MIN_STARS, message = "Stars must be at least 1")
    @Max(value = MAX_STARS, message = "Stars must be at most 5")
    private Integer stars;

    @Size(max = MAX_COMMENT_LEN, message = "Comment cannot exceed 500 characters")
    private String comment;

    // --- Getters and Setters ---
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public Integer getStars() { return stars; }
    public void setStars(Integer stars) { this.stars = stars; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}