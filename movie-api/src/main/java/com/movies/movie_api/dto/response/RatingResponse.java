package com.movies.movie_api.dto.response;

import java.time.LocalDateTime;

public class RatingResponse {

    private String userName;
    private Integer stars;
    private String comment;
    private LocalDateTime createdAt;

    public RatingResponse(String userName, Integer stars, String comment, LocalDateTime createdAt) {
        this.userName = userName;
        this.stars = stars;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public String getUserName() { return userName; }
    public Integer getStars() { return stars; }
    public String getComment() { return comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
