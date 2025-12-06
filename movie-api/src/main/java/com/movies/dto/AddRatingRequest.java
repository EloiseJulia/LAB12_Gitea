package com.movies.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Request to add a new rating")
public class AddRatingRequest {

    @NotNull(message = "Movie id is required")
    @Schema(description = "Movie ID", example = "1", required = true)
    private Long movieId;

    @NotBlank(message = "User name must not be blank")
    @Size(min = 2, max = 50, message = "User name must be between 2 and 50 characters")
    @Schema(description = "Username", example = "john_doe", required = true)
    private String userName;

    @NotNull(message = "Stars are required")
    @Min(value = 1, message = "Stars must be at least 1")
    @Max(value = 5, message = "Stars must be at most 5")
    @Schema(description = "Rating stars (1-5)", example = "5", required = true)
    private Integer stars;

    @Size(max = 500, message = "Comment must be up to 500 characters")
    @Schema(description = "Optional comment", example = "Great movie!")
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

