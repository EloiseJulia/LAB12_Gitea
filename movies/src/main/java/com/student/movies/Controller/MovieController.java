package com.student.movies.Controller;

import com.student.movies.dto.MovieRequest;
import com.student.movies.dto.MovieResponse;
import com.student.movies.service.MovieService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    // GET all movies
    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAll() {
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    // GET movie by id
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    // GET movie average rating
    @GetMapping("/{id}/average-rating")
    public ResponseEntity<Double> getAverage(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getAverageRating(id));
    }

    // CREATE movie
    @PostMapping
    public ResponseEntity<MovieResponse> create(@RequestBody MovieRequest req) {
        MovieResponse created = movieService.createMovie(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // UPDATE movie
    @PutMapping("/{id}")
    public ResponseEntity<MovieResponse> update(
            @PathVariable Long id,
            @RequestBody MovieRequest req) {
        MovieResponse updated = movieService.updateMovie(id, req);
        return ResponseEntity.ok(updated);
    }

    // DELETE movie
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }
}
