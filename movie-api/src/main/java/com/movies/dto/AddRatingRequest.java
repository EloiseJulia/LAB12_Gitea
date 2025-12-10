package com.movies.dto;

import jakarta.validation.constraints.*;

public class AddRatingRequest {

    @NotNull(message = "Movie ID is required")
    private Long movieId;

    @NotBlank(message = "User name is required")
    @Size(min = 2, max = 50, message = "User name must be 2-50 characters")
    private String userName;

    @NotNull(message = "Stars is required")
    @Min(value = 1, message = "Minimum rating is 1")
    @Max(value = 5, message = "Maximum rating is 5")
    private Integer stars;

    @Size(max = 500, message = "Comment cannot exceed 500 characters")
    private String comment;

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
}