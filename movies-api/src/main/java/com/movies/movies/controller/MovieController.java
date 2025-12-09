package com.movies.movies.controller;

import com.movies.movies.dto.MovieResponse;
import com.movies.movies.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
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

    @GetMapping
    @Operation(summary = "Get all movies", description = "Retrieve a list of all movies with their average ratings")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved all movies")
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        List<MovieResponse> movies = movieService.getAllMovies();
        return ResponseEntity.ok(movies);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get movie by ID", description = "Retrieve a specific movie by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movie found"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<MovieResponse> getMovieById(
            @Parameter(description = "Movie ID") @PathVariable Long id) {
        MovieResponse movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }

    @GetMapping("/{id}/average")
    @Operation(summary = "Get average rating", description = "Get the average rating for a specific movie")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Average rating calculated"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<Double> getAverageRating(
            @Parameter(description = "Movie ID") @PathVariable Long id) {
        Double average = movieService.getAverageRating(id);
        return ResponseEntity.ok(average);
    }
}
