package com.movies.controller;

import com.movies.dto.MovieDetailsResponse;
import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAllMovies(
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Integer year) {

        if (genre != null) {
            return ResponseEntity.ok(movieService.getMoviesByGenre(genre));
        } else if (year != null) {
            return ResponseEntity.ok(movieService.getMoviesByYear(year));
        } else {
            return ResponseEntity.ok(movieService.getAllMovies());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    @GetMapping("/{id}/average")
    public ResponseEntity<Double> getAverageRating(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getAverageRating(id));
    }

    // Bonus 3 endpoint
    @GetMapping("/{id}/details")
    public ResponseEntity<MovieDetailsResponse> getMovieDetails(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieDetails(id));
    }
}