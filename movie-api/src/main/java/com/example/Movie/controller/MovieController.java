package com.example.Movie.controller;

import com.example.Movie.dto.MovieResponse;
import com.example.Movie.model.Movie;
import com.example.Movie.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
@Tag(name = "Movies", description = "Movie management endpoints")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @Operation(
        summary = "Get all movies",
        description = "Retrieves a paginated list of all movies with their average ratings"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved movies",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = MovieResponse.class))
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error"
        )
    })
    @GetMapping
    public ResponseEntity<Page<MovieResponse>> getAllMovies(
            @Parameter(description = "Pagination parameters")
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(movieService.getAllMovies(pageable));
    }

    @Operation(
        summary = "Get movie by ID",
        description = "Retrieves a specific movie by its ID with detailed information"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved movie",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = MovieResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Movie not found"
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(
            @Parameter(description = "ID of the movie to retrieve", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    @Operation(
        summary = "Get average rating for a movie",
        description = "Calculates and returns the average rating for a specific movie"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully calculated average rating",
            content = @Content(mediaType = "application/json",
                schema = @Schema(type = "number", format = "double"))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Movie not found"
        )
    })
    @GetMapping("/{id}/average")
    public ResponseEntity<Double> getAverageRating(
            @Parameter(description = "ID of the movie", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(movieService.getAverageRating(id));
    }

    @Operation(
        summary = "Search movies by title",
        description = "Searches for movies by title (case-insensitive, partial match)",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved matching movies",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = MovieResponse.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Requires authentication"
        )
    })
    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<MovieResponse>> searchMovies(
            @Parameter(description = "Search query (movie title)", required = true, example = "inception")
            @RequestParam String query,
            @Parameter(description = "Maximum number of results", example = "10")
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(movieService.searchMovies(query, limit));
    }

    @Operation(
        summary = "Filter movies by genre",
        description = "Retrieves movies filtered by genre",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved filtered movies",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = MovieResponse.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Requires authentication"
        )
    })
    @GetMapping("/genre/{genre}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<MovieResponse>> getMoviesByGenre(
            @Parameter(description = "Genre to filter by", required = true, example = "Sci-Fi")
            @PathVariable String genre) {
        return ResponseEntity.ok(movieService.getMoviesByGenre(genre));
    }

    @Operation(
        summary = "Get trending movies",
        description = "Retrieves trending movies based on recent ratings",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved trending movies",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = MovieResponse.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Requires authentication"
        )
    })
    @GetMapping("/trending")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<MovieResponse>> getTrendingMovies(
            @Parameter(description = "Time period", example = "week")
            @RequestParam(defaultValue = "week") String period,
            @Parameter(description = "Limit results", example = "10")
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(movieService.getTrendingMovies(period, limit));
    }

    @Operation(
        summary = "Create a new movie",
        description = "Creates a new movie (Admin only)",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Movie created successfully",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = MovieResponse.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Requires authentication"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Requires admin role"
        )
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MovieResponse> createMovie(@RequestBody Movie movie) {
        return ResponseEntity.ok(movieService.createMovie(movie));
    }

    @Operation(
        summary = "Update a movie",
        description = "Updates an existing movie (Admin only)",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Movie updated successfully",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = MovieResponse.class))
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Requires authentication"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Requires admin role"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Movie not found"
        )
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MovieResponse> updateMovie(
            @PathVariable Long id,
            @RequestBody Movie movie) {
        return ResponseEntity.ok(movieService.updateMovie(id, movie));
    }

    @Operation(
        summary = "Delete a movie",
        description = "Deletes a movie (Admin only)",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "Movie deleted successfully"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Requires authentication"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Requires admin role"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Movie not found"
        )
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }
}