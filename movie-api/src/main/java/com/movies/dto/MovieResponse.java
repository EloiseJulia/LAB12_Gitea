package com.movies.dto;

public class MovieResponse {
    private Long id;
    private String title;
    private String director;
    private int releaseYear;
    private String genre;
    private Double averageRating;
    private int totalRatings;

    // Constructor, Getters, Setters
    public MovieResponse(Long id, String title, String director, int releaseYear, String genre, Double averageRating, int totalRatings) {
        this.id = id;
        this.title = title;
        this.director = director;
        this.releaseYear = releaseYear;
        this.genre = genre;
        this.averageRating = averageRating;
        this.totalRatings = totalRatings;
    }

    // Getters needed for JSON serialization
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDirector() { return director; }
    public int getReleaseYear() { return releaseYear; }
    public String getGenre() { return genre; }
    public Double getAverageRating() { return averageRating; }
    public int getTotalRatings() { return totalRatings; }
}