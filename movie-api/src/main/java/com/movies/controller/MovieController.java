package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
@Tag(name = "Movies", description = "Movie management operations")
@SecurityRequirement(name = "bearerAuth")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @Operation(summary = "Get all movies", description = "Return a list of all movies in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved the movie list"),
        @ApiResponse(responseCode = "401", description = "Unauthenticated or invalid token"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        List<MovieResponse> movies = movieService.getAllMovies();
        return ResponseEntity.ok(movies);
    }

    @Operation(summary = "Get movie by ID", description = "Get movie details by movie ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved movie details"),
        @ApiResponse(responseCode = "404", description = "The movie does not exist"),
        @ApiResponse(responseCode = "401", description = "Unauthenticated or invalid token"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(
            @Parameter(description = "Movie ID", required = true, example = "1")
            @PathVariable Long id) {
        MovieResponse movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }

    @Operation(summary = "Get the average movie rating", description = "Get the average rating of a specified movie")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully obtained the average rating"),
        @ApiResponse(responseCode = "404", description = "The movie does not exist"),
        @ApiResponse(responseCode = "401", description = "Unauthenticated or invalid token"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{id}/average")
    public ResponseEntity<Double> getAverageRating(
            @Parameter(description = "Movie ID", required = true, example = "1")
            @PathVariable Long id) {
        Double averageRating = movieService.getAverageRating(id);
        return ResponseEntity.ok(averageRating);
    }
}