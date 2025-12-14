package com.movies.movie_api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp; // 新增导入

import java.time.LocalDateTime; // 新增导入

@Entity
@Table(name = "ratings")
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int score;

    @ManyToOne(optional = false)
    @JoinColumn(name = "movie_id")
    private Movie movie;

    // 新增字段: 创建时间，使用 @CreationTimestamp 自动填充
    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    public Rating() {
    }

    public Rating(int score, Movie movie) {
        this.score = score;
        this.movie = movie;
    }

    public Long getId() {
        return id;
    }

    public int getScore() {
        return score;
    }

    public Movie getMovie() {
        return movie;
    }

    // 新增 Getter
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    // 新增 Setter (虽然有 @CreationTimestamp，但为了完整性保留)
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}