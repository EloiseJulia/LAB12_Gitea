package com.movies.dto;

import jakarta.validation.constraints.*;

public class AddRatingRequest {
    @NotNull(message = "movieId is required")
    private Long movieId;

    @NotBlank(message = "userName is required")
    @Size(min = 2, max = 50, message = "userName length must be 2-50")
    private String userName;

    @NotNull(message = "stars is required")
    @Min(value = 1, message = "stars must be between 1 and 5")
    @Max(value = 5, message = "stars must be between 1 and 5")
    private Integer stars;

    @Size(max = 500, message = "comment too long (max 500)")
    private String comment;

    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public Integer getStars() { return stars; }
    public void setStars(Integer stars) { this.stars = stars; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
