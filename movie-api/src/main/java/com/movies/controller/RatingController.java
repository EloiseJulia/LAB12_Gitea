package com.movies.controller;

import com.movies.model.Rating;
import com.movies.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {
    
    @Autowired
    private RatingService ratingService;
    
    @GetMapping("/reviewer/{reviewerName}")
    public ResponseEntity<List<Rating>> getRatingsByReviewer(@PathVariable String reviewerName) {
        List<Rating> ratings = ratingService.getRatingsByReviewer(reviewerName);
        return ResponseEntity.ok(ratings);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Rating> updateRating(
            @PathVariable Long id,
            @Valid @RequestBody Rating ratingDetails) {  // 添加 @Valid
        Rating updatedRating = ratingService.updateRating(id, ratingDetails);
        return ResponseEntity.ok(updatedRating);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRating(@PathVariable Long id) {
        ratingService.deleteRating(id);
        return ResponseEntity.noContent().build();
    }
}