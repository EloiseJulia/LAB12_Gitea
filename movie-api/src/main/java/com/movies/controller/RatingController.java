package com.movies.controller;

import com.movies.model.Rating;
import com.movies.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/movies/{movieId}/ratings")
@Tag(name = "Ratings", description = "Movie rating management endpoints")
public class RatingController {
    
    @Autowired
    private RatingService ratingService;

    @GetMapping
    @Operation(summary = "Get all ratings for a movie", description = "Returns all ratings for the specified movie")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved ratings"),
        @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<List<Rating>> getAllRatings(
            @Parameter(description = "ID of the movie") @PathVariable Long movieId) {
        try {
            return ResponseEntity.ok(ratingService.getRatingsByMovieId(movieId));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get rating by ID", description = "Returns a specific rating for a movie")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved rating"),
        @ApiResponse(responseCode = "404", description = "Rating not found")
    })
    public ResponseEntity<Rating> getRatingById(
            @Parameter(description = "ID of the movie") @PathVariable Long movieId,
            @Parameter(description = "ID of the rating") @PathVariable Long id) {
        Optional<Rating> ratingOpt = ratingService.getRatingById(id);
        if (ratingOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Rating rating = ratingOpt.get();
        if (!rating.getMovie().getId().equals(movieId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rating);
    }

    @PostMapping
    @Operation(summary = "Create a new rating", description = "Adds a new rating to the specified movie")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Rating successfully created"),
        @ApiResponse(responseCode = "404", description = "Movie not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<Rating> createRating(
            @Parameter(description = "ID of the movie") @PathVariable Long movieId,
            @Valid @RequestBody Rating rating) {
        try {
            Rating createdRating = ratingService.createRating(movieId, rating);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdRating);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a rating", description = "Updates an existing rating")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Rating successfully updated"),
        @ApiResponse(responseCode = "404", description = "Rating not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<Rating> updateRating(
            @Parameter(description = "ID of the movie") @PathVariable Long movieId,
            @Parameter(description = "ID of the rating") @PathVariable Long id,
            @Valid @RequestBody Rating rating) {
        try {
            Rating updatedRating = ratingService.updateRating(id, rating);
            // Verify the rating belongs to the specified movie
            if (!updatedRating.getMovie().getId().equals(movieId)) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(updatedRating);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a rating", description = "Deletes a rating by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Rating successfully deleted"),
        @ApiResponse(responseCode = "404", description = "Rating not found")
    })
    public ResponseEntity<Void> deleteRating(
            @Parameter(description = "ID of the movie") @PathVariable Long movieId,
            @Parameter(description = "ID of the rating") @PathVariable Long id) {
        try {
            // First check if the rating belongs to the movie
            Rating rating = ratingService.getRatingById(id)
                .orElseThrow(() -> new RuntimeException("Rating not found"));
            
            if (!rating.getMovie().getId().equals(movieId)) {
                return ResponseEntity.notFound().build();
            }
            
            ratingService.deleteRating(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/reviewer/{reviewerName}")
    @Operation(summary = "Get ratings by reviewer", description = "Returns ratings by a specific reviewer for the movie")
    public ResponseEntity<List<Rating>> getRatingsByReviewer(
            @Parameter(description = "ID of the movie") @PathVariable Long movieId,
            @Parameter(description = "Name of the reviewer") @PathVariable String reviewerName) {
        try {
            // First verify movie exists
            ratingService.getRatingsByMovieId(movieId);
            List<Rating> ratings = ratingService.getRatingsByReviewer(reviewerName);
            // Filter ratings for this specific movie
            ratings.removeIf(rating -> !rating.getMovie().getId().equals(movieId));
            return ResponseEntity.ok(ratings);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/average")
    @Operation(summary = "Get average rating for a movie", description = "Returns the average rating score for the movie")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully calculated average"),
        @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<Double> getAverageRating(
            @Parameter(description = "ID of the movie") @PathVariable Long movieId) {
        try {
            Double average = ratingService.getAverageRatingForMovie(movieId);
            return ResponseEntity.ok(average);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/count")
    @Operation(summary = "Get rating count for a movie", description = "Returns the number of ratings for the movie")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved count"),
        @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<Long> getRatingCount(
            @Parameter(description = "ID of the movie") @PathVariable Long movieId) {
        try {
            Long count = ratingService.getRatingCountForMovie(movieId);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
