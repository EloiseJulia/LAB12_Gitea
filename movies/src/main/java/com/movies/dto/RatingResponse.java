package com.movies.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

public class RatingResponse {
    @Schema(example = "10")
    private Long id;

    @Schema(example = "alice")
    private String userName;

    @Schema(example = "5")
    private Integer stars;

    @Schema(example = "Loved it, great pacing and acting.")
    private String comment;

    @Schema(example = "2025-12-14T12:00:00")
    private LocalDateTime createdAt;

    public RatingResponse() {

    }

    public RatingResponse(Long id, String userName, Integer stars, String comment, LocalDateTime createdAt) {
        this.id = id;
        this.userName = userName;
        this.stars = stars;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setId(Long id) {
        this.id = id;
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

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

}
