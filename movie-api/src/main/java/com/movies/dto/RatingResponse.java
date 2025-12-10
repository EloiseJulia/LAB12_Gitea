package com.movies.dto;

import java.time.LocalDateTime;

public class RatingResponse {
    private Long id;
    private String userName;
    private Integer stars;
    private String comment;
    private LocalDateTime createdAt;

    public RatingResponse(Long id, String userName, Integer stars, String comment, LocalDateTime createdAt) {
        this.id = id;
        this.userName = userName;
        this.stars = stars;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    // Getters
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
}