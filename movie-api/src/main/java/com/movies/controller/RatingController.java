package com.movies.controller;

import com.movies.model.Rating;
import com.movies.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ratings")

public class RatingController {
    private final RatingService ratingService;

  
    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @GetMapping
    public ResponseEntity<List<Rating>> getAllRatings() {
        return ResponseEntity.ok(ratingService.getAllRatings());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Rating> getRatingById(@PathVariable Long id) {
        return ResponseEntity.ok(ratingService.getRatingById(id));
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<Rating>> getRatingsByMovieId(@PathVariable Long movieId) {
        return ResponseEntity.ok(ratingService.getRatingsByMovieId(movieId));
    }

    @PostMapping("/movie/{movieId}")
    public ResponseEntity<Rating> createRating(@PathVariable Long movieId, @Valid @RequestBody Rating rating) {
        Rating createdRating = ratingService.createRating(movieId, rating);
        return new ResponseEntity<>(createdRating, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Rating> updateRating(@PathVariable Long id, @Valid @RequestBody Rating ratingDetails) {
        return ResponseEntity.ok(ratingService.updateRating(id, ratingDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRating(@PathVariable Long id) {
        ratingService.deleteRating(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/movie/{movieId}/average")
    public ResponseEntity<Double> getAverageRatingByMovieId(@PathVariable Long movieId) {
        return ResponseEntity.ok(ratingService.getAverageRatingByMovieId(movieId));
    }
}