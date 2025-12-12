package com.movies.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@Table(name = "ratings")
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long movieId;

    @Min(1) @Max(5)
    private int stars;

    private String comment;

    public Rating(Long movieId, int stars, String comment) {
        this.movieId = movieId;
        this.stars = stars;
        this.comment = comment;
    }
}