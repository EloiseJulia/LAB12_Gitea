package com.example.filmdb.dto;

import com.example.filmdb.entity.Review;
import java.time.LocalDateTime;

public class ReviewDTO {

    private Long id;
    private Long filmId;
    private String reviewerName;
    private Integer score;
    private String comment;
    private LocalDateTime createdAt;

    public ReviewDTO() {}

    public static ReviewDTO fromEntity(Review review) {
        ReviewDTO dto = new ReviewDTO();
        dto.setId(review.getId());
        dto.setFilmId(review.getFilm().getId());
        dto.setReviewerName(review.getReviewerName());
        dto.setScore(review.getScore());
        dto.setComment(review.getComment());
        dto.setCreatedAt(review.getCreatedAt());
        return dto;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFilmId() { return filmId; }
    public void setFilmId(Long filmId) { this.filmId = filmId; }

    public String getReviewerName() { return reviewerName; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
