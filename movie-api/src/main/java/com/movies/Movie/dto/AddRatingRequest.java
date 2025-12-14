package com.movies.Movie.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AddRatingRequest {
    @NotBlank(message = "Username cannot be blank")
    private String username;

    @NotNull(message = "Score is required")
    @Min(value = 1, message = "Score must be at least 1.0")
    @Max(value = 5, message = "Score must be at most 5.0")
    private Double score;

    private String comment;
}