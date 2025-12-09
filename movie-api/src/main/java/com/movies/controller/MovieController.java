package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.service.MovieService; // ✅ 使用真正的服务类
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService; // ✅ 正确注入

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
        Double averageRating = movieService.getAverageRating(id);
        return ResponseEntity.ok(averageRating);
    }
}