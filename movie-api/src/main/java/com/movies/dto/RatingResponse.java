package com.movies.dto;

import java.time.LocalDateTime;

public class RatingResponse {
    private Long id;
    private String userName;
    private int stars;
    private String comment;
    private LocalDateTime createdAt;

    public RatingResponse(Long id, String userName, int stars, String comment, LocalDateTime createdAt) {
        this.id = id;
        this.userName = userName;
        this.stars = stars;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    // Getters
    public Long getId() { return id; }
    public String getUserName() { return userName; }
    public int getStars() { return stars; }
    public String getComment() { return comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}