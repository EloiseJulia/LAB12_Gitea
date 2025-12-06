package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Exposes read-only movie endpoints; delegates all logic to the service.
@RestController
@RequestMapping("/api/movies")
@Tag(name = "Movies", description = "Movie management endpoints")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    @Operation(summary = "Get all movies", description = "Retrieve a list of all movies with their ratings")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved movies")
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get movie by ID", description = "Retrieve a specific movie by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Movie found"),
        @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<MovieResponse> getMovieById(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    @GetMapping("/{id}/average")
    @Operation(summary = "Get average rating", description = "Get the average rating for a specific movie")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Average rating calculated"),
        @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<Double> getAverageRating(@PathVariable Long id) {
        Double average = movieService.getAverageRating(id);
        if (average == null) {
            return ResponseEntity.ok().body(null);
        }
        return ResponseEntity.ok(average);
    }
}

