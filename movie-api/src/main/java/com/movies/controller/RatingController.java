package com.movies.controller;

import com.movies.entity.Rating;
import com.movies.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        List<Rating> ratings = ratingService.getAllRatings();
        return ResponseEntity.ok(ratings);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Rating> getRatingById(@PathVariable Long id) {
        Rating rating = ratingService.getRatingById(id);
        return ResponseEntity.ok(rating);
    }
    
    @PostMapping("/movie/{movieId}")
    public ResponseEntity<Rating> createRating(@PathVariable Long movieId, @Valid @RequestBody Rating rating) {
        Rating createdRating = ratingService.createRating(movieId, rating);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRating);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Rating> updateRating(@PathVariable Long id, @Valid @RequestBody Rating rating) {
        Rating updatedRating = ratingService.updateRating(id, rating);
        return ResponseEntity.ok(updatedRating);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRating(@PathVariable Long id) {
        ratingService.deleteRating(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<Rating>> getRatingsByMovie(@PathVariable Long movieId) {
        List<Rating> ratings = ratingService.getRatingsByMovieId(movieId);
        return ResponseEntity.ok(ratings);
    }
    
    @GetMapping("/movie/{movieId}/average")
    public ResponseEntity<Map<String, Object>> getAverageRating(@PathVariable Long movieId) {
        double average = ratingService.getAverageRatingForMovie(movieId);
        Map<String, Object> response = new HashMap<>();
        response.put("movieId", movieId);
        response.put("averageRating", average);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/reviewer/{reviewerName}")
    public ResponseEntity<List<Rating>> getRatingsByReviewer(@PathVariable String reviewerName) {
        List<Rating> ratings = ratingService.getRatingsByReviewer(reviewerName);
        return ResponseEntity.ok(ratings);
    }
}
