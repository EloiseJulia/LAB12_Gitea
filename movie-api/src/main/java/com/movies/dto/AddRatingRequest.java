package com.movies.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class AddRatingRequest {
    @NotNull private Long movieId;
    @NotBlank private String userName;
    @Min(1) @Max(5) private Integer stars;
    private String comment;
}
