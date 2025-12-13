package com.movies.movie_api.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.movies.movie_api.dto.MovieResponse;
import com.movies.movie_api.service.MovieService;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private static final Logger logger = LoggerFactory.getLogger(MovieController.class);

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        logger.info("Received request to get all movies");

        List<MovieResponse> movies = movieService.getAllMovies();
        return ResponseEntity.ok(movies);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(@PathVariable Long id) {
        logger.info("Received request to get movie with id: {}", id);

        MovieResponse movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }

    @GetMapping("/{id}/average")
    public ResponseEntity<Double> getAverageRating(@PathVariable Long id) {
        logger.info("Received request to get average rating for movie id: {}", id);

        Double averageRating = movieService.getAverageRating(id);

        if (averageRating == null) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }

        return ResponseEntity.ok(averageRating);
    }

    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<MovieResponse>> getMoviesByGenre(@PathVariable String genre) {
        logger.info("Received request to get movies by genre: {}", genre);

        List<MovieResponse> movies = movieService.getMoviesByGenre(genre);
        return ResponseEntity.ok(movies);
    }

    @GetMapping("/year/{year}")
    public ResponseEntity<List<MovieResponse>> getMoviesByYear(@PathVariable Integer year) {
        logger.info("Received request to get movies by year: {}", year);

        List<MovieResponse> movies = movieService.getMoviesByYear(year);
        return ResponseEntity.ok(movies);
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getMovieCount() {
        logger.info("Received request to get movie count");

        long count = movieService.getMovieCount();
        return ResponseEntity.ok(count);
    }
}