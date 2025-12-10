package com.movies.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@Table(name = "ratings")
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "movie_id")
    private Movie movie;

    private String userName;
    private Integer stars;
    private String comment;
    private LocalDateTime createdAt;

    public Rating(Movie movie, String userName, Integer stars, String comment) {
        this.movie = movie;
        this.userName = userName;
        this.stars = stars;
        this.comment = comment;
        this.createdAt = LocalDateTime.now();
    }
}
