package com.movies.demo.controller;

import com.movies.demo.dto.MovieDetailsResponse;
import com.movies.demo.dto.MovieResponse;
import com.movies.demo.service.MovieService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public ResponseEntity<?> getAllMovies(
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Integer year) {

        List<MovieResponse> movies;
        if (genre != null && year != null) {
            movies = movieService.getMoviesByGenreAndYear(genre, year);
        } else if (genre != null) {
            movies = movieService.getMoviesByGenre(genre);
        } else if (year != null) {
            movies = movieService.getMoviesByYear(year);
        } else {
            movies = movieService.getAllMovies();
        }
        return ResponseEntity.ok(movies);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMovieById(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    @GetMapping("/{id}/average")
    public ResponseEntity<?> getAverageRating(@PathVariable Long id) {
        Double avg = movieService.getAverageRating(id);
        return ResponseEntity.ok(avg);
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<?> getMovieDetails(@PathVariable Long id) {
        MovieDetailsResponse details = movieService.getMovieDetails(id);
        return ResponseEntity.ok(details);
    }
}