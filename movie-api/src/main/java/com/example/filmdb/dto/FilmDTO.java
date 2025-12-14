package com.example.filmdb.dto;

import com.example.filmdb.entity.Film;

public class FilmDTO {

    private Long id;
    private String title;
    private String director;
    private Integer year;
    private String genre;
    private String description;
    private Double avgScore;
    private Integer voteCount;

    public FilmDTO() {}

    public static FilmDTO fromEntity(Film film) {
        FilmDTO dto = new FilmDTO();
        dto.setId(film.getId());
        dto.setTitle(film.getTitle());
        dto.setDirector(film.getDirector());
        dto.setYear(film.getYear());
        dto.setGenre(film.getGenre());
        dto.setDescription(film.getDescription());
        dto.setAvgScore(film.getAvgScore());
        dto.setVoteCount(film.getVoteCount());
        return dto;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getAvgScore() { return avgScore; }
    public void setAvgScore(Double avgScore) { this.avgScore = avgScore; }

    public Integer getVoteCount() { return voteCount; }
    public void setVoteCount(Integer voteCount) { this.voteCount = voteCount; }
}
