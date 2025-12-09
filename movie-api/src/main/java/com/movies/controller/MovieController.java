package com.movies.controller;

import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.service.MovieService;
import com.movies.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    
    @Autowired
    private MovieService movieService;
    
    @Autowired
    private RatingService ratingService;
    
    @GetMapping
    public ResponseEntity<List<Movie>> getAllMovies() {
        List<Movie> movies = movieService.getAllMovies();
        return ResponseEntity.ok(movies);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable Long id) {
        Movie movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Movie>> searchMovies(@RequestParam String title) {
        List<Movie> movies = movieService.searchMoviesByTitle(title);
        return ResponseEntity.ok(movies);
    }
    
    @PostMapping
    public ResponseEntity<Movie> createMovie(@Valid @RequestBody Movie movie) {
        Movie createdMovie = movieService.createMovie(movie);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMovie);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Movie> updateMovie(@PathVariable Long id, @Valid @RequestBody Movie movieDetails) {
        Movie updatedMovie = movieService.updateMovie(id, movieDetails);
        return ResponseEntity.ok(updatedMovie);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/{movieId}/ratings")
    public ResponseEntity<List<Rating>> getMovieRatings(@PathVariable Long movieId) {
        List<Rating> ratings = ratingService.getRatingsByMovieId(movieId);
        return ResponseEntity.ok(ratings);
    }
    
    @PostMapping("/{movieId}/ratings")
    public ResponseEntity<Rating> addRatingToMovie(@PathVariable Long movieId, 
                                                   @Valid @RequestBody Rating rating) {
        Rating createdRating = ratingService.addRatingToMovie(movieId, rating);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRating);
    }
    
    @GetMapping("/{id}/average-rating")
    public ResponseEntity<Map<String, Object>> getAverageRating(@PathVariable Long id) {
        double averageRating = movieService.calculateAverageRating(id);
        Map<String, Object> response = new HashMap<>();
        response.put("movieId", id);
        response.put("averageRating", averageRating);
        return ResponseEntity.ok(response);
    }
}
