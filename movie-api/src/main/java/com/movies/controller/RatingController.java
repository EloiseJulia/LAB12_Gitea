package com.movies.controller;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {
    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    public ResponseEntity<RatingResponse> addRating(@Valid @RequestBody AddRatingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ratingService.addRating(request));
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<RatingResponse>> getRatingsByMovie(@PathVariable Long movieId) {
        return ResponseEntity.ok(ratingService.getRatingsByMovieId(movieId));
    }
}