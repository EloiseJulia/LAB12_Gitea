package com.movies.controller;

import com.movies.model.Rating;
import com.movies.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {
    @Autowired
    private RatingService service;

    @PostMapping
    public ResponseEntity<?> addRating(@RequestBody Rating rating) {
        try {
            return ResponseEntity.ok(service.addRating(rating));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/movie/{movieId}")
    public List<Rating> getByMovie(@PathVariable Long movieId) {
        return service.getRatingsByMovie(movieId);
    }
}
