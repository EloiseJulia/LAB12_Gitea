package com.movies.dto;

public class RatingSimpleDTO {
    private Long id;
    private Integer score;
    private String username;

    public RatingSimpleDTO() {}

    public RatingSimpleDTO(Long id, Integer score, String username) {
        this.id = id;
        this.score = score;
        this.username = username;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}