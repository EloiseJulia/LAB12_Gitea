package com.example.Movie.controller;

import com.example.Movie.dto.AddRatingRequest;
import com.example.Movie.dto.RatingResponse;
import com.example.Movie.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@Tag(name = "Ratings", description = "Rating management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @Operation(
        summary = "Add a rating",
        description = "Adds a new rating to a movie. Requires authentication."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Rating created successfully",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = RatingResponse.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid input"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Movie not found"
        ),
        @ApiResponse(
            responseCode = "409",
            description = "User has already rated this movie"
        )
    })
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<RatingResponse> addRating(
            @Parameter(description = "Rating details", required = true)
            @Valid @RequestBody AddRatingRequest request) {
        RatingResponse rating = ratingService.addRating(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(rating);
    }

    @Operation(
        summary = "Get ratings by movie ID",
        description = "Retrieves all ratings for a specific movie with pagination"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved ratings",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = RatingResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Movie not found"
        )
    })
    @GetMapping("/movie/{movieId}")
    public ResponseEntity<Page<RatingResponse>> getRatingsByMovie(
            @Parameter(description = "ID of the movie", required = true, example = "1")
            @PathVariable Long movieId,
            @Parameter(description = "Pagination parameters")
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ratingService.getRatingsByMovieId(movieId, pageable));
    }

    @Operation(
        summary = "Get user's ratings",
        description = "Retrieves all ratings by the authenticated user",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved user's ratings",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = RatingResponse.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Requires authentication"
        )
    })
    @GetMapping("/my-ratings")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<RatingResponse>> getMyRatings() {
        return ResponseEntity.ok(ratingService.getMyRatings());
    }

    @Operation(
        summary = "Update rating",
        description = "Updates an existing rating. Only the rating owner can update.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Rating updated successfully",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = RatingResponse.class))
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Not the rating owner"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Rating not found"
        )
    })
    @PutMapping("/{ratingId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<RatingResponse> updateRating(
            @Parameter(description = "ID of the rating to update", required = true, example = "1")
            @PathVariable Long ratingId,
            @Parameter(description = "Updated rating details", required = true)
            @Valid @RequestBody AddRatingRequest request) {
        return ResponseEntity.ok(ratingService.updateRating(ratingId, request));
    }

    @Operation(
        summary = "Delete rating",
        description = "Deletes a rating. Only the rating owner or admin can delete.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "Rating deleted successfully"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Not authorized to delete"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Rating not found"
        )
    })
    @DeleteMapping("/{ratingId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteRating(
            @Parameter(description = "ID of the rating to delete", required = true, example = "1")
            @PathVariable Long ratingId) {
        ratingService.deleteRating(ratingId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Get recent ratings",
        description = "Retrieves recent ratings across all movies"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved recent ratings",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = RatingResponse.class))
        )
    })
    @GetMapping("/recent")
    public ResponseEntity<List<RatingResponse>> getRecentRatings(
            @Parameter(description = "Number of recent ratings to retrieve", example = "20")
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(ratingService.getRecentRatings(limit));
    }
}