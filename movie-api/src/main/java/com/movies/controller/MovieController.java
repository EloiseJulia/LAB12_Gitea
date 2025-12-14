package com.movies.controller;

import com.movies.dto.RatingRequest;
import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.service.MovieService;
import com.movies.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movies")
@Tag(name = "Movies", description = "Movie management API endpoints")
public class MovieController {
    private final MovieService movieService;
    private final RatingService ratingService;

    @Autowired
    public MovieController(MovieService movieService, RatingService ratingService) {
        this.movieService = movieService;
        this.ratingService = ratingService;
    }

    @GetMapping
    @Operation(summary = "Get all movies", description = "Retrieve a list of all movies")
    public ResponseEntity<List<Movie>> getAllMovies() {
        List<Movie> movies = movieService.getAllMovies();
        return ResponseEntity.ok(movies);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get movie by ID", description = "Retrieve a specific movie by its ID")
    public ResponseEntity<Movie> getMovieById(@PathVariable Long id) {
        Movie movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }

    @PostMapping
    @Operation(summary = "Create a new movie", description = "Create a new movie with the provided details")
    public ResponseEntity<Movie> createMovie(@Valid @RequestBody Movie movie) {
        Movie createdMovie = movieService.createMovie(movie);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMovie);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Movie> updateMovie(@PathVariable Long id, @Valid @RequestBody Movie movie) {
        Movie updatedMovie = movieService.updateMovie(id, movie);
        return ResponseEntity.ok(updatedMovie);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/ratings")
    public ResponseEntity<List<Rating>> getMovieRatings(@PathVariable Long id) {
        List<Rating> ratings = ratingService.getRatingsByMovieId(id);
        return ResponseEntity.ok(ratings);
    }

    @PostMapping("/{id}/ratings")
    @Operation(summary = "Add rating to movie", description = "Add a rating to a specific movie")
    public ResponseEntity<Rating> createRating(@PathVariable Long id, @Valid @RequestBody RatingRequest ratingRequest) {
        Rating rating = new Rating();
        rating.setScore(ratingRequest.getScore());
        rating.setComment(ratingRequest.getComment());
        Rating createdRating = ratingService.createRating(id, rating);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRating);
    }

    @ExceptionHandler(com.movies.exception.MovieNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleMovieNotFound(com.movies.exception.MovieNotFoundException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(com.movies.exception.InvalidRatingException.class)
    public ResponseEntity<Map<String, String>> handleInvalidRating(com.movies.exception.InvalidRatingException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}

