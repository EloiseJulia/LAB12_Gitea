package com.movie.dto;

import java.time.LocalDateTime;

public class RatingResponse {
    
    private Long id;
    private String userName;
    private Integer stars;
    private String comment;
    private LocalDateTime createdAt;
    private Long movieId;
    private String movieTitle;
    
    public RatingResponse() {
    }
    
    public RatingResponse(Long id, String userName, Integer stars, 
                         String comment, LocalDateTime createdAt, 
                         Long movieId, String movieTitle) {
        this.id = id;
        this.userName = userName;
        this.stars = stars;
        this.comment = comment;
        this.createdAt = createdAt;
        this.movieId = movieId;
        this.movieTitle = movieTitle;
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
    
    public Long getMovieId() {
        return movieId;
    }
    
    public void setMovieId(Long movieId) {
        this.movieId = movieId;
    }
    
    public String getMovieTitle() {
        return movieTitle;
    }
    
    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }
}