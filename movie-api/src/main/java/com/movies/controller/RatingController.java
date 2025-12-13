package com.movies.controller;

import com.movies.entity.Rating;
import com.movies.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/movies/{movieId}/ratings")
public class RatingController {
    
    private final RatingService ratingService;
    
    @Autowired
    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }
    
    @GetMapping
    public ResponseEntity<List<Rating>> getRatingsByMovieId(@PathVariable Long movieId) {
        List<Rating> ratings = ratingService.getRatingsByMovieId(movieId);
        return ResponseEntity.ok(ratings);
    }
    
    @PostMapping
    public ResponseEntity<Rating> createRating(@PathVariable Long movieId, @Valid @RequestBody Rating rating) {
        try {
            Rating createdRating = ratingService.createRating(movieId, rating);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdRating);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{ratingId}")
    public ResponseEntity<Rating> getRatingById(@PathVariable Long movieId, @PathVariable Long ratingId) {
        return ratingService.getRatingById(ratingId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{ratingId}")
    public ResponseEntity<Rating> updateRating(@PathVariable Long movieId, @PathVariable Long ratingId, @Valid @RequestBody Rating rating) {
        try {
            Rating updatedRating = ratingService.updateRating(ratingId, rating);
            return ResponseEntity.ok(updatedRating);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @DeleteMapping("/{ratingId}")
    public ResponseEntity<Void> deleteRating(@PathVariable Long movieId, @PathVariable Long ratingId) {
        try {
            ratingService.deleteRating(ratingId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

