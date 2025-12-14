package com.movies.controller;

import com.movies.exception.MovieNotFoundException;
import com.movies.exception.RatingNotFoundException;
import com.movies.model.Rating;
import com.movies.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;

    @Autowired
    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @GetMapping
    public ResponseEntity<List<Rating>> getAllRatings() {
        return ResponseEntity.ok(ratingService.getAllRatings());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Rating> getRatingById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(ratingService.getRatingById(id));
        } catch (RatingNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<Rating>> getRatingsByMovieId(@PathVariable Long movieId) {
        try {
            return ResponseEntity.ok(ratingService.getRatingsByMovieId(movieId));
        } catch (MovieNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @PostMapping("/movie/{movieId}")
    public ResponseEntity<Rating> createRating(@PathVariable Long movieId, @Valid @RequestBody Rating rating) {
        try {
            Rating createdRating = ratingService.createRating(movieId, rating);
            return new ResponseEntity<>(createdRating, HttpStatus.CREATED);
        } catch (MovieNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Rating> updateRating(@PathVariable Long id, @Valid @RequestBody Rating ratingDetails) {
        try {
            return ResponseEntity.ok(ratingService.updateRating(id, ratingDetails));
        } catch (RatingNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRating(@PathVariable Long id) {
        try {
            ratingService.deleteRating(id);
            return ResponseEntity.noContent().build();
        } catch (RatingNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/movie/{movieId}/average")
    public ResponseEntity<Double> getAverageRatingByMovieId(@PathVariable Long movieId) {
        try {
            return ResponseEntity.ok(ratingService.getAverageRatingByMovieId(movieId));
        } catch (MovieNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }
}