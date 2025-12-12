package com.movies.dto;

public record TokenResponse(String token, long expiresInSeconds) {
}
