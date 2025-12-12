package com.movies.controller;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/ratings")
@Tag(name = "Ratings", description = "Movie rating endpoints")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    @Operation(
            summary = "Add a rating", 
            description = "Add a new rating to a movie (requires authentication)",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<RatingResponse> addRating(@Valid @RequestBody AddRatingRequest request) {
        return new ResponseEntity<>(ratingService.addRating(request), HttpStatus.CREATED);
    }

    @GetMapping("/movie/{movieId}")
    @Operation(summary = "Get ratings by movie (paginated)", description = "Returns paginated ratings for a specific movie")
    public ResponseEntity<Page<RatingResponse>> getRatingsByMovie(
            @PathVariable Long movieId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(ratingService.getRatingsByMovieIdPaged(movieId, page, size));
    }
}
