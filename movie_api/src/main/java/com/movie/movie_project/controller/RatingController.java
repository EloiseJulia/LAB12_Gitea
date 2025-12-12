package com.movie.movie_project.controller;

import com.movie.movie_project.dto.AddRatingRequest;
import com.movie.movie_project.dto.RatingResponse;
import com.movie.movie_project.service.RatingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@Validated
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    public ResponseEntity<RatingResponse> addRating(@Valid @RequestBody AddRatingRequest request) {
        RatingResponse response = ratingService.addRating(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<RatingResponse>> getRatingsByMovie(@PathVariable Long movieId) {
        return ResponseEntity.ok(ratingService.getRatingsByMovieId(movieId));
    }
}
