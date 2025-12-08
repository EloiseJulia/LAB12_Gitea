package com.xianqinglin.movies.dto;

import java.util.Objects;

public class MovieResponse {

    private Long id;
    private String title;
    private String director;
    private Integer releaseYear;
    private String genre;
    private Double averageRating; // can be null if no ratings
    private Integer totalRatings;

    // Constructors
    public MovieResponse() {
    }

    public MovieResponse(Long id,
            String title,
            String director,
            Integer releaseYear,
            String genre,
            Double averageRating,
            Integer totalRatings) {
        this.id = id;
        this.title = title;
        this.director = director;
        this.releaseYear = releaseYear;
        this.genre = genre;
        this.averageRating = averageRating;
        this.totalRatings = totalRatings;
    }

    // Getters and Setters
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

    // equals, hashCode, toString
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof MovieResponse))
            return false;
        MovieResponse that = (MovieResponse) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(title, that.title) &&
                Objects.equals(director, that.director) &&
                Objects.equals(releaseYear, that.releaseYear) &&
                Objects.equals(genre, that.genre) &&
                Objects.equals(averageRating, that.averageRating) &&
                Objects.equals(totalRatings, that.totalRatings);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, director, releaseYear, genre, averageRating, totalRatings);
    }

    @Override
    public String toString() {
        return "MovieResponse{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", director='" + director + '\'' +
                ", releaseYear=" + releaseYear +
                ", genre='" + genre + '\'' +
                ", averageRating=" + averageRating +
                ", totalRatings=" + totalRatings +
                '}';
    }
}