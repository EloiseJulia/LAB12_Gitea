package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
@Validated
@Tag(name = "Movies", description = "Movie management endpoints")
public class MovieController {
    
    private final MovieService movieService;
    
    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }
    
    @GetMapping
    @Operation(summary = "Get all movies", 
               description = "Retrieve a list of all movies with average ratings")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved movies"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        return ResponseEntity.ok(movieService.getAllMovies());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get movie by ID", 
               description = "Retrieve a specific movie by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Movie found"),
        @ApiResponse(responseCode = "404", description = "Movie not found"),
        @ApiResponse(responseCode = "400", description = "Invalid ID format")
    })
    public ResponseEntity<MovieResponse> getMovieById(
            @Parameter(description = "ID of the movie to retrieve") 
            @PathVariable @Min(value = 1, message = "Movie ID must be greater than 0") Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }
    
    @GetMapping("/{id}/average")
    @Operation(summary = "Get average rating", 
               description = "Get the average rating for a specific movie")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Average rating calculated"),
        @ApiResponse(responseCode = "404", description = "Movie not found"),
        @ApiResponse(responseCode = "400", description = "Invalid ID format")
    })
    public ResponseEntity<Double> getAverageRating(
            @PathVariable @Min(value = 1, message = "Movie ID must be greater than 0") Long id) {
        return ResponseEntity.ok(movieService.getAverageRating(id));
    }
    
    @GetMapping("/genre/{genre}")
    @Operation(summary = "Get movies by genre", 
               description = "Retrieve movies filtered by genre")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Movies found"),
        @ApiResponse(responseCode = "400", description = "Invalid genre format")
    })
    public ResponseEntity<List<MovieResponse>> getMoviesByGenre(
            @PathVariable 
            @Pattern(regexp = "^[a-zA-Z\\s-]+$", message = "Genre can only contain letters, spaces and hyphens")
            String genre) {
        return ResponseEntity.ok(movieService.getMoviesByGenre(genre));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search movies", 
               description = "Search movies by title keyword")
    public ResponseEntity<List<MovieResponse>> searchMovies(
            @Parameter(description = "Search keyword") 
            @RequestParam String keyword) {
        return ResponseEntity.ok(movieService.searchMovies(keyword));
    }
}