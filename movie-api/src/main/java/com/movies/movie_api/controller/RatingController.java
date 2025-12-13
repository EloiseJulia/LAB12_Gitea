package com.movies.movie_api.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.movies.movie_api.dto.AddRatingRequest;
import com.movies.movie_api.dto.RatingResponse;
import com.movies.movie_api.service.RatingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {
    
    private static final Logger logger = LoggerFactory.getLogger(RatingController.class);
    
    private final RatingService ratingService;
    
    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }
    
    @PostMapping
    public ResponseEntity<RatingResponse> addRating(@Valid @RequestBody AddRatingRequest request) {
        logger.info("Received request to add rating for movie id: {}", request.getMovieId());
        
        RatingResponse rating = ratingService.addRating(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(rating);
    }
    
    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<RatingResponse>> getRatingsByMovie(@PathVariable Long movieId) {
        logger.info("Received request to get ratings for movie id: {}", movieId);
        
        List<RatingResponse> ratings = ratingService.getRatingsByMovieId(movieId);
        return ResponseEntity.ok(ratings);
    }
    
    @GetMapping("/count")
    public ResponseEntity<Long> getRatingCount() {
        logger.info("Received request to get rating count");
        
        long count = ratingService.getRatingCount();
        return ResponseEntity.ok(count);
    }
    
    @GetMapping("/user/{userName}")
    public ResponseEntity<List<RatingResponse>> getRatingsByUser(@PathVariable String userName) {
        logger.info("Received request to get ratings for user: {}", userName);
        
        List<RatingResponse> ratings = ratingService.getRatingsByUserName(userName);
        return ResponseEntity.ok(ratings);
    }
}