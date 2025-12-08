package com.movies.controller;

import com.movies.dto.RatingDTO;
import com.movies.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
@Tag(name = "Ratings", description = "Movie rating endpoints")
public class RatingController {
    
    private final RatingService ratingService;
    
    @GetMapping("/movie/{movieId}")
    @Operation(summary = "Get ratings for a movie", description = "Retrieve all ratings for a specific movie")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ratings retrieved"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<List<RatingDTO>> getRatingsByMovie(
            @Parameter(description = "Movie ID") @PathVariable Long movieId) {
        return ResponseEntity.ok(ratingService.getRatingsByMovieId(movieId));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get rating by ID", description = "Retrieve a specific rating by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rating found"),
            @ApiResponse(responseCode = "404", description = "Rating not found")
    })
    public ResponseEntity<RatingDTO> getRatingById(
            @Parameter(description = "Rating ID") @PathVariable Long id) {
        return ResponseEntity.ok(ratingService.getRatingById(id));
    }
    
    @PostMapping
    @Operation(summary = "Create a rating", description = "Create a new rating for a movie (requires authentication)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rating created"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Movie not found"),
            @ApiResponse(responseCode = "409", description = "Already rated this movie")
    })
    public ResponseEntity<RatingDTO> createRating(
            @Valid @RequestBody RatingDTO ratingDTO,
            Authentication authentication) {
        String username = authentication != null ? authentication.getName() : null;
        RatingDTO created = ratingService.createRating(ratingDTO, username);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update a rating", description = "Update an existing rating (requires authentication)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rating updated"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Rating not found")
    })
    public ResponseEntity<RatingDTO> updateRating(
            @Parameter(description = "Rating ID") @PathVariable Long id,
            @Valid @RequestBody RatingDTO ratingDTO,
            Authentication authentication) {
        String username = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(ratingService.updateRating(id, ratingDTO, username));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a rating", description = "Delete an existing rating (requires authentication)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Rating deleted"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Rating not found")
    })
    public ResponseEntity<Void> deleteRating(
            @Parameter(description = "Rating ID") @PathVariable Long id,
            Authentication authentication) {
        String username = authentication != null ? authentication.getName() : null;
        ratingService.deleteRating(id, username);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/movie/{movieId}/average")
    @Operation(summary = "Get average rating", description = "Get the average rating for a movie")
    public ResponseEntity<Double> getAverageRating(
            @Parameter(description = "Movie ID") @PathVariable Long movieId) {
        return ResponseEntity.ok(ratingService.getAverageRating(movieId));
    }
    
    @GetMapping("/user")
    @Operation(summary = "Get user's ratings", description = "Get all ratings by the authenticated user")
    public ResponseEntity<List<RatingDTO>> getUserRatings(Authentication authentication) {
        return ResponseEntity.ok(ratingService.getUserRatings(authentication.getName()));
    }
}

