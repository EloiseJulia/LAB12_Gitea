package com.movies.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Movie response with aggregated rating information")
public class MovieResponse {

    @Schema(description = "Movie ID", example = "1")
    private Long id;

    @Schema(description = "Movie title", example = "Inception")
    private String title;

    @Schema(description = "Director name", example = "Christopher Nolan")
    private String director;

    @Schema(description = "Release year", example = "2010")
    private Integer releaseYear;

    @Schema(description = "Movie genre", example = "Sci-Fi")
    private String genre;

    @Schema(description = "Average rating (1-5)", example = "4.5")
    private Double averageRating;

    @Schema(description = "Total number of ratings", example = "10")
    private Integer totalRatings;

    public MovieResponse() {
    }

    public MovieResponse(Long id, String title, String director, Integer releaseYear,
                         String genre, Double averageRating, Integer totalRatings) {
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Integer getTotalRatings() {
        return totalRatings;
    }

    public void setTotalRatings(Integer totalRatings) {
        this.totalRatings = totalRatings;
    }
}

