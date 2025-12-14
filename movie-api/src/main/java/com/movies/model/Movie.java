package com.movies.model;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;
@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class Movie {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String director;
    private Integer releaseYear;
    private String genre;
    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL)
    private List<Rating> ratings = new ArrayList<>();
    public Movie(String title, String director, Integer releaseYear, String genre) {
        this.title = title; this.director = director; this.releaseYear = releaseYear; this.genre = genre;
    }
}
