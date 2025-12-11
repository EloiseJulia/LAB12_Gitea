package com.movies.dto;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AddRatingRequest {
    @NotNull(message = "Movie ID is required")
    private Long movieId;

    @NotBlank(message = "Username is required")
    @Size(min = 2, max = 50, message = "Username must be between 2 and 50 characters")
    private String userName;

    @NotNull(message = "Stars are required")
    @Min(value = 1, message = "Stars must be at least 1")
    @Max(value = 5, message = "Stars must be at most 5")
    private Integer stars;

    @Size(max = 500, message = "Comment must be less than 500 characters")
    private String comment;
}
