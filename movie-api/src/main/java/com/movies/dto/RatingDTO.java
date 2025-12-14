package com.movies.dto;

public class RatingDTO {
    private Long id;
    private Integer score;
    private String comment;
    private String username;
    private Long movieId; // 只存电影ID，不存Movie对象

    public RatingDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
}