package com.movies.controller;
import com.movies.dto.AddRatingRequest;
import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import com.movies.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api")
public class MovieController {
    private final MovieService movieService;
    private final RatingService ratingService;
    public MovieController(MovieService movieService, RatingService ratingService) {
        this.movieService = movieService; this.ratingService = ratingService;
    }
    @GetMapping("/movies")
    public List<MovieResponse> getAllMovies() { return movieService.getAllMovies(); }
    @GetMapping("/movies/{id}")
    public ResponseEntity<MovieResponse> getMovie(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }
    @PostMapping("/ratings")
    public ResponseEntity<Void> addRating(@Valid @RequestBody AddRatingRequest request) {
        ratingService.addRating(request);
        return ResponseEntity.ok().build();
    }
}
