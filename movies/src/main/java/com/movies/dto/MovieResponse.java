package com.movies.dto;

import jakarta.persistence.Column;
import io.swagger.v3.oas.annotations.media.Schema;

public class MovieResponse {
    @Schema(example = "1")
    private Long id;

    @Schema(example = "Inception")
    private String title;

    @Schema(example = "Christopher Nolan")
    private String director;

    @Schema(example = "2010")
    private Integer releaseYear;

    @Schema(example = "Sci-Fi")
    private String genre;

    @Column(nullable = true)
    @Schema(example = "4.5")
    private Double averageRating;

    @Schema(example = "12")
    private Integer totalRatings;

    public MovieResponse() {

    }

    public MovieResponse(Long id, String title, String director, Integer releaseYear, String genre,
            Double averageRating, Integer totalRatings) {
        this.id = id;
        this.title = title;
        this.director = director;
        this.releaseYear = releaseYear;
        this.genre = genre;
        this.averageRating = averageRating;
        this.totalRatings = totalRatings;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public void setTotalRatings(Integer totalRatings) {
        this.totalRatings = totalRatings;
    }

    public String getTitle() {
        return title;
    }

    public String getDirector() {
        return director;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public String getGenre() {
        return genre;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public Integer getTotalRatings() {
        return totalRatings;
    }
}
