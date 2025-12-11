package com.student.movies.dto;

import lombok.Data;

@Data
public class MovieRequest {
    private String title;
    private String description;
    private int releaseYear;
    private String director;
    private String genre;
}
