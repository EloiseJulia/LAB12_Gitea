package com.movies.movies.controller;

import com.movies.movies.dto.AddRatingRequest;
import com.movies.movies.dto.RatingResponse;
import com.movies.movies.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@Tag(name = "Ratings", description = "Movie rating management endpoints")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    @Operation(summary = "Add a rating", description = "Add a new rating to a movie (requires authentication)")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rating created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid rating data"),
            @ApiResponse(responseCode = "404", description = "Movie not found"),
            @ApiResponse(responseCode = "403", description = "Authentication required")
    })
    public ResponseEntity<RatingResponse> addRating(@Valid @RequestBody AddRatingRequest request) {
        RatingResponse rating = ratingService.addRating(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(rating);
    }

    @GetMapping("/movie/{movieId}")
    @Operation(summary = "Get ratings for a movie", description = "Retrieve all ratings for a specific movie")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ratings retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<List<RatingResponse>> getRatingsByMovie(
            @Parameter(description = "Movie ID") @PathVariable Long movieId) {
        List<RatingResponse> ratings = ratingService.getRatingsByMovieId(movieId);
        return ResponseEntity.ok(ratings);
    }
}
