package com.movies.movie_api.controller;

import com.movies.movie_api.dto.request.AddRatingRequest;
import com.movies.movie_api.dto.response.RatingResponse;
import com.movies.movie_api.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ratings")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    public ResponseEntity<RatingResponse> create(@Valid @RequestBody AddRatingRequest req) {
        return ResponseEntity.ok(ratingService.addRating(req));
    }
}
