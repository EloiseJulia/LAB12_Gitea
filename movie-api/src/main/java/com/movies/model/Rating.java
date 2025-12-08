package com.movies.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ratings")
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int stars; // 1-5
    private Long movieId; // 关联电影ID

    public Rating() {}

    public Rating(Long movieId, int stars) {
        this.movieId = movieId;
        this.stars = stars;
    }

    // Getters Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
}