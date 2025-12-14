package com.example.filmdb.controller;

import com.example.filmdb.dto.CreateReviewRequest;
import com.example.filmdb.dto.ReviewDTO;
import com.example.filmdb.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<ReviewDTO> addReview(@Valid @RequestBody CreateReviewRequest request) {
        ReviewDTO created = reviewService.addReview(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/film/{filmId}")
    public ResponseEntity<List<ReviewDTO>> getReviewsByFilm(@PathVariable Long filmId) {
        return ResponseEntity.ok(reviewService.getReviewsByFilm(filmId));
    }

    @GetMapping("/film/{filmId}/average")
    public ResponseEntity<Double> getAverageScore(@PathVariable Long filmId) {
        return ResponseEntity.ok(reviewService.getAverageScore(filmId));
    }
}
