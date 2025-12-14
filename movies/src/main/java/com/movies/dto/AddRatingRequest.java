package com.movies.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public class AddRatingRequest {
    @NotNull(message = "Movie ID is required")
    @Schema(example = "1")
    private Long movieId;

    @NotBlank(message = "User name is required")
    @Size(min = 2, max = 50, message = "User name must be between 2 and 50 characters")
    @Schema(example = "alice")
    private String userName;

    @NotNull(message = "Stars rating is required")
    @Min(value = 1, message = "Stars must be at least 1")
    @Max(value = 5, message = "Stars must be at most 5")
    @Schema(example = "5")
    private Integer stars;

    @Size(max = 500, message = "Comment must not exceed 500 characters")
    @Schema(example = "Loved it, great pacing and acting.")
    private String comment;

    public AddRatingRequest() {

    }

    public AddRatingRequest(Long movieId, String userName, Integer stars, String comment) {
        this.movieId = movieId;
        this.userName = userName;
        this.stars = stars;
        this.comment = comment;
    }

    public Long getMovieId() {
        return movieId;
    }

    public String getUserName() {
        return userName;
    }

    public Integer getStars() {
        return stars;
    }

    public String getComment() {
        return comment;
    }

    public void setMovieId(Long movieId) {
        this.movieId = movieId;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setStars(Integer stars) {
        this.stars = stars;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

}
