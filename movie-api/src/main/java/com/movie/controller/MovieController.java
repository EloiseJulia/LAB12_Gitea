package com.movie.controller;

import com.movie.dto.MovieResponse;
import com.movie.service.MovieService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Min;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    
    private final MovieService movieService;
    
    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }
    
    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        List<MovieResponse> movies = movieService.getAllMovies();
        return ResponseEntity.ok(movies);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(@PathVariable Long id) {
        MovieResponse movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }
    
    @GetMapping("/{id}/average")
    public ResponseEntity<Double> getAverageRating(@PathVariable Long id) {
        Double average = movieService.getAverageRating(id);
        return ResponseEntity.ok(average);
    }
    
    @GetMapping(params = "genre")
    public ResponseEntity<List<MovieResponse>> getMoviesByGenre(
            @RequestParam String genre) {
        List<MovieResponse> movies = movieService.getMoviesByGenre(genre);
        return ResponseEntity.ok(movies);
    }
    
    @GetMapping(params = "year")
    public ResponseEntity<List<MovieResponse>> getMoviesByYear(
            @RequestParam @Min(1888) Integer year) {
        List<MovieResponse> movies = movieService.getMoviesByYear(year);
        return ResponseEntity.ok(movies);
    }
}