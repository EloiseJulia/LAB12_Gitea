package com.movies.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieDTO {
    
    private Long id;
    
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be less than 255 characters")
    private String title;
    
    @NotBlank(message = "Director is required")
    @Size(max = 100, message = "Director name must be less than 100 characters")
    private String director;
    
    @Size(max = 50, message = "Genre must be less than 50 characters")
    private String genre;
    
    @NotNull(message = "Release date is required")
    private LocalDate releaseDate;
    
    @Size(max = 1000, message = "Description must be less than 1000 characters")
    private String description;
    
    private Double averageRating;
    
    private Integer ratingCount;
}

