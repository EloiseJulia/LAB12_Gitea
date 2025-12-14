package com.movies.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record TokenResponse(
        @Schema(example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...dummy") String token,
        @Schema(example = "3600") long expiresInSeconds) {
}
