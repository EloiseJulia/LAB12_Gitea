package com.movies.movie_api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class RatingRequest {
    @NotNull(message = "Rating value is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer value;

    private String comment;

    @NotNull(message = "Movie ID is required")
    private Long movieId;

    public RatingRequest() {
    }

    public RatingRequest(Integer value, String comment, Long movieId) {
        this.value = value;
        this.comment = comment;
        this.movieId = movieId;
    }

    // Getters and Setters
    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Long getMovieId() {
        return movieId;
    }

    public void setMovieId(Long movieId) {
        this.movieId = movieId;
    }

    @Override
    public String toString() {
        return "RatingRequest{" +
                "value=" + value +
                ", comment='" + comment + '\'' +
                ", movieId=" + movieId +
                '}';
    }
}