package com.movies.movie_api.controller;

import com.movies.movie_api.dto.AddRatingRequest;
import com.movies.movie_api.dto.RatingResponse;
import com.movies.movie_api.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@Tag(name = "Ratings", description = "Rating management endpoints")
public class RatingController {

    private final RatingService ratingService;

    // Constructor injection
    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    @Operation(summary = "Add a new rating", description = "Add a rating for a specific movie")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rating successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid rating value or movie not found"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<RatingResponse> addRating(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Rating details", required = true) @Valid @RequestBody AddRatingRequest request) {
        RatingResponse ratingResponse = ratingService.addRating(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ratingResponse);
    }

    @GetMapping("/movie/{movieId}")
    @Operation(summary = "Get ratings by movie", description = "Returns all ratings for a specific movie")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved ratings"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<List<RatingResponse>> getRatingsByMovie(
            @Parameter(description = "Movie ID", required = true, example = "1") @PathVariable Long movieId) {
        List<RatingResponse> ratings = ratingService.getRatingsByMovieId(movieId);
        return ResponseEntity.ok(ratings);
    }
}
