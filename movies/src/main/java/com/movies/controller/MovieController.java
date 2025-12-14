package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @Operation(summary = "List all movies")
    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        List<MovieResponse> movies = movieService.getAllMovies();
        return ResponseEntity.ok(movies);
    }

    @Operation(summary = "Get movie details by ID")
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(
            @Parameter(example = "1") @PathVariable Long id) {
        MovieResponse movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }

    @Operation(summary = "Get movie average rating by ID")
    @GetMapping("/{id}/average")
    public ResponseEntity<Double> getAverageRating(
            @Parameter(example = "1") @PathVariable Long id) {
        Double averageRating = movieService.getAverageRating(id);
        return ResponseEntity.ok(averageRating);
    }
}