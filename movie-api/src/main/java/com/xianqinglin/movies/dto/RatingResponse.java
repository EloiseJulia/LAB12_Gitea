package com.xianqinglin.movies.dto;

import java.time.LocalDateTime;
import java.util.Objects;

public class RatingResponse {

    private Long id;
    private String userName;
    private Integer stars;
    private String comment;
    private LocalDateTime createdAt;

    // Constructors
    public RatingResponse() {
    }

    public RatingResponse(Long id,
            String userName,
            Integer stars,
            String comment,
            LocalDateTime createdAt) {
        this.id = id;
        this.userName = userName;
        this.stars = stars;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // equals, hashCode, toString
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof RatingResponse))
            return false;
        RatingResponse that = (RatingResponse) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(userName, that.userName) &&
                Objects.equals(stars, that.stars) &&
                Objects.equals(comment, that.comment) &&
                Objects.equals(createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userName, stars, comment, createdAt);
    }

    @Override
    public String toString() {
        return "RatingResponse{" +
                "id=" + id +
                ", userName='" + userName + '\'' +
                ", stars=" + stars +
                ", comment='" + comment + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}