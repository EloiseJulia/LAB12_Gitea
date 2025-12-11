package com.fannie.demo.controller;

import com.fannie.demo.model.Movie;
import com.fannie.demo.model.Rating;
import com.fannie.demo.service.MovieService;
import com.fannie.demo.service.RatingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    private final MovieService movieService;
    private final RatingService ratingService;

    public MovieController(MovieService movieService, RatingService ratingService) {
        this.movieService = movieService;
        this.ratingService = ratingService;
    }

    // GET /api/movies
    @GetMapping
    public ResponseEntity<List<Movie>> getAllMovies() {
        return ResponseEntity.ok(movieService.findAll());
    }

    // GET /api/movies/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable Long id) {
        // ResourceNotFoundException 会自动处理为 404
        Movie movie = movieService.findById(id); 
        return ResponseEntity.ok(movie);
    }

    // POST /api/movies
    @PostMapping
    public ResponseEntity<Movie> createMovie(@RequestBody Movie movie) {
        Movie savedMovie = movieService.save(movie);
        return new ResponseEntity<>(savedMovie, HttpStatus.CREATED);
    }
    
    // POST /api/movies/{id}/ratings
    @PostMapping("/{id}/ratings")
    public ResponseEntity<?> addRatingToMovie(
            @PathVariable("id") Long movieId, 
            @RequestParam Integer score) {
        
        try {
            Rating newRating = ratingService.addRating(movieId, score);
            return new ResponseEntity<>(newRating, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            // 处理评分验证失败 (例如分数不在 1-5 之间)
            return ResponseEntity.badRequest().body(e.getMessage()); 
        }
    }
}