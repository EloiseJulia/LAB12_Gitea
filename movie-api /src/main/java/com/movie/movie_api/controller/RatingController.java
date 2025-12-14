package com.movie.movie-api.controller;

import com.movie.movie-api.entity.Rating;
import com.movie.movie-api.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/movies/{movieId}/ratings")
public class RatingController {
    
    @Autowired
    private RatingService ratingService;
    
    @GetMapping
    public ResponseEntity<List<Rating>> getRatingsByMovie(@PathVariable Long movieId) {
        List<Rating> ratings = ratingService.getRatingsByMovieId(movieId);
        return ResponseEntity.ok(ratings);
    }
    
    @GetMapping("/{ratingId}")
    public ResponseEntity<Rating> getRatingById(@PathVariable Long movieId, @PathVariable Long ratingId) {
        Rating rating = ratingService.getRatingById(ratingId);
        return ResponseEntity.ok(rating);
    }
    
    @PostMapping
    public ResponseEntity<Rating> createRating(@PathVariable Long movieId, @Valid @RequestBody Rating rating) {
        Rating createdRating = ratingService.createRating(movieId, rating);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRating);
    }
    
    @PutMapping("/{ratingId}")
    public ResponseEntity<Rating> updateRating(@PathVariable Long movieId, @PathVariable Long ratingId, 
                                               @Valid @RequestBody Rating ratingDetails) {
        Rating updatedRating = ratingService.updateRating(ratingId, ratingDetails);
        return ResponseEntity.ok(updatedRating);
    }
    
    @DeleteMapping("/{ratingId}")
    public ResponseEntity<Void> deleteRating(@PathVariable Long movieId, @PathVariable Long ratingId) {
        ratingService.deleteRating(ratingId);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/average")
    public ResponseEntity<Double> getAverageRating(@PathVariable Long movieId) {
        Double average = ratingService.getAverageRatingForMovie(movieId);
        return ResponseEntity.ok(average);
    }
}