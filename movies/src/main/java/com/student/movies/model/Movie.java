package com.student.movies.model;

import jakarta.persistence.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String description;

    private int releaseYear;

    private String director;

    private String genre;

    public Movie(String title, String description, int releaseYear, String director) {
        this.title = title;
        this.description = description;
        this.releaseYear = releaseYear;
        this.director = director;
    }

    public Movie(String title, String description, int releaseYear, String director, String genre) {
        this.title = title;
        this.description = description;
        this.releaseYear = releaseYear;
        this.director = director;
        this.genre = genre;
    }
}
