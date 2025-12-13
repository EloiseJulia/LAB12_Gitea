package com.movies.movie_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "movie_ratings") // 🌟 关键修复：指定表名，防止和数据库关键字冲突
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long movieId;
    private int stars; // 1-5
    private String comment;

    public Rating() {}

    public Rating(Long movieId, int stars, String comment) {
        this.movieId = movieId;
        this.stars = stars;
        this.comment = comment;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
