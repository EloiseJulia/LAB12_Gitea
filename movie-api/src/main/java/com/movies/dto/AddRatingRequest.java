package com.movies.dto;

import com.movies.service.RatingService;
import jakarta.validation.constraints.*;

/**
 * Request DTO for adding a new rating to a movie.
 * Rating stars must be between MIN_RATING (1) and MAX_RATING (5) as defined in RatingService.
 */
public class AddRatingRequest {

    @NotNull(message = "Movie ID is required")
    private Long movieId;

    @NotBlank(message = "User name is required")
    @Size(min = 2, max = 50, message = "User name must be between 2 and 50 characters")
    private String userName;

    @NotNull(message = "Stars are required")
    @Min(value = RatingService.MIN_RATING, message = "Stars must be at least " + RatingService.MIN_RATING)
    @Max(value = RatingService.MAX_RATING, message = "Stars must be at most " + RatingService.MAX_RATING)
    private Integer stars;

    @Size(max = 500, message = "Comment must not exceed 500 characters")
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
