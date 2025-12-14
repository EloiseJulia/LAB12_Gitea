package com.movies.controller;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import com.movies.service.RatingService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@Validated
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping("/api/movies/{movieId}/ratings")
    public ResponseEntity<RatingResponse> addRating(
            @PathVariable Long movieId,
            @Valid @RequestBody AddRatingRequest request) {

        request.setMovieId(movieId);
        RatingResponse response = ratingService.addRating(request);
        return ResponseEntity.ok(response);
    }
}