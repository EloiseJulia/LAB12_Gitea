package com.movies.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Rating response information")
public class RatingResponse {

    @Schema(description = "Rating ID", example = "1")
    private Long id;

    @Schema(description = "Username who created the rating", example = "john_doe")
    private String userName;

    @Schema(description = "Rating stars (1-5)", example = "5")
    private Integer stars;

    @Schema(description = "Rating comment", example = "Great movie!")
    private String comment;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    public RatingResponse() {
    }

    public RatingResponse(Long id, String userName, Integer stars,
                          String comment, LocalDateTime createdAt) {
        this.id = id;
        this.userName = userName;
        this.stars = stars;
        this.comment = comment;
        this.createdAt = createdAt;
    }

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
}

