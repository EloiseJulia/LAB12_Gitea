package com.movies.Movie.controller;

import com.movies.Movie.dto.AddRatingRequest;
import com.movies.Movie.dto.RatingResponse;
import com.movies.Movie.service.RatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies/{movieId}/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    @PostMapping
    public ResponseEntity<RatingResponse> addRating(
            @PathVariable Long movieId,
            @Valid @RequestBody AddRatingRequest request) {
        return new ResponseEntity<>(ratingService.addRating(movieId, request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<RatingResponse>> getRatingsByMovieId(@PathVariable Long movieId) {
        return ResponseEntity.ok(ratingService.getRatingsByMovieId(movieId));
    }

    @DeleteMapping("/{ratingId}")
    public ResponseEntity<Void> deleteRating(@PathVariable Long ratingId) {
        ratingService.deleteRating(ratingId);
        return ResponseEntity.noContent().build();
    }
}