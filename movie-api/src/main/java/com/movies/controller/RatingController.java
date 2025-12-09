package com.movies.controller;

import com.movies.dto.ApiResponse;
import com.movies.dto.RatingDTO;
import com.movies.service.RatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
public class RatingController {
    
    private final RatingService ratingService;
    
    @GetMapping("/movie/{movieId}")
    public ResponseEntity<ApiResponse<List<RatingDTO>>> getMovieRatings(@PathVariable Long movieId) {
        List<RatingDTO> ratings = ratingService.getRatingsByMovieId(movieId);
        return ResponseEntity.ok(ApiResponse.success(ratings));
    }
    
    @PostMapping("/movie/{movieId}")
    public ResponseEntity<ApiResponse<RatingDTO>> addRating(
            @PathVariable Long movieId,
            @Valid @RequestBody RatingDTO ratingDTO) {
        RatingDTO createdRating = ratingService.addRatingToMovie(movieId, ratingDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Rating added successfully", createdRating));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRating(@PathVariable Long id) {
        ratingService.deleteRating(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/movie/{movieId}/average")
    public ResponseEntity<ApiResponse<Double>> getAverageRating(@PathVariable Long movieId) {
        Double average = ratingService.getAverageRatingForMovie(movieId);
        return ResponseEntity.ok(ApiResponse.success(average));
    }
}