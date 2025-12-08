package com.movies.demo.controller;

import com.movies.demo.dto.AddRatingRequest;
import com.movies.demo.dto.RatingResponse;
import com.movies.demo.service.RatingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    public ResponseEntity<?> addRating(@Valid @RequestBody AddRatingRequest request) {
        RatingResponse response = ratingService.addRating(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<?> getRatingsByMovie(@PathVariable Long movieId) {
        List<RatingResponse> ratings = ratingService.getRatingsByMovieId(movieId);
        return ResponseEntity.ok(ratings);
    }
}