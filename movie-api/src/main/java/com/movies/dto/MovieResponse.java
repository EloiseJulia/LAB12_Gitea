package com.movies.dto;

public class MovieResponse {
    private Long id;
    private String title;
    private String director;
    private Integer releaseYear;
    private String genre;
    private Double averageRating;
    private Integer totalRatings;

    // Constructor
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

    // Getters
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDirector() { return director; }
    public Integer getReleaseYear() { return releaseYear; }
    public String getGenre() { return genre; }
    public Double getAverageRating() { return averageRating; }
    public Integer getTotalRatings() { return totalRatings; }
    
    // Setters
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }
    public void setTotalRatings(Integer totalRatings) { this.totalRatings = totalRatings; }
}