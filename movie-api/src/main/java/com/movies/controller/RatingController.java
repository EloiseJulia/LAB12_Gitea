package com.movies.controller;

import com.movies.dto.RatingDTO;
import com.movies.dto.RatingSimpleDTO;
import com.movies.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @GetMapping
    public ResponseEntity<List<RatingSimpleDTO>> getAllRatings() {
        // 修复类型匹配：返回RatingSimpleDTO
        return ResponseEntity.ok(ratingService.getAllRatingDTOs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RatingSimpleDTO> getRatingById(@PathVariable Long id) {
        // 修复类型匹配：返回RatingSimpleDTO
        return ResponseEntity.ok(ratingService.getRatingDTOById(id));
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<RatingSimpleDTO>> getRatingsByMovieId(@PathVariable Long movieId) {
        // 修复方法调用：补充getRatingsByMovieId方法
        return ResponseEntity.ok(ratingService.getRatingsByMovieId(movieId));
    }

    @PostMapping
    public ResponseEntity<Void> createRating(@Valid @RequestBody RatingDTO ratingDTO) {
        // 修复参数匹配：只传RatingDTO，不传多余参数
        ratingService.createRating(ratingDTO);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RatingSimpleDTO> updateRating(
            @PathVariable Long id,
            @Valid @RequestBody RatingDTO ratingDTO
    ) {
        return ResponseEntity.ok(ratingService.updateRating(id, ratingDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRating(@PathVariable Long id) {
        ratingService.deleteRating(id);
        return ResponseEntity.noContent().build();
    }
}