package com.movies.controller;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@Validated
@Tag(name = "Ratings", description = "Movie rating endpoints")
public class RatingController {
    
    private final RatingService ratingService;
    
    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }
    
    @PostMapping
    @Operation(summary = "Add a rating", 
               description = "Add a new rating to a movie")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Rating created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid rating data"),
        @ApiResponse(responseCode = "404", description = "Movie not found"),
        @ApiResponse(responseCode = "409", description = "User already rated this movie")
    })
    public ResponseEntity<RatingResponse> addRating(
            @Valid @RequestBody AddRatingRequest request) {
        RatingResponse response = ratingService.addRating(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/movie/{movieId}")
    @Operation(summary = "Get ratings for a movie", 
               description = "Retrieve all ratings for a specific movie")
    public ResponseEntity<List<RatingResponse>> getRatingsByMovie(
            @PathVariable @Min(value = 1, message = "Movie ID must be greater than 0") Long movieId) {
        return ResponseEntity.ok(ratingService.getRatingsByMovieId(movieId));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get rating by ID", 
               description = "Retrieve a specific rating by its ID")
    public ResponseEntity<RatingResponse> getRatingById(
            @PathVariable @Min(value = 1, message = "Rating ID must be greater than 0") Long id) {
        return ResponseEntity.ok(ratingService.getRatingById(id));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a rating", 
               description = "Delete a rating by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Rating deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Rating not found"),
        @ApiResponse(responseCode = "400", description = "Invalid ID format")
    })
    public ResponseEntity<Void> deleteRating(
            @PathVariable @Min(value = 1, message = "Rating ID must be greater than 0") Long id) {
        ratingService.deleteRating(id);
        return ResponseEntity.noContent().build();
    }
}