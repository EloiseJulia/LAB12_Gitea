package com.movies.dto;

import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
                @NotBlank @Schema(example = "user") String username,
                @NotBlank @Schema(example = "password") String password) {
}
