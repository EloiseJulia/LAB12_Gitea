package com.movies.controller;

import com.movies.model.Movie;
import com.movies.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    @Autowired
    private MovieService service;

    @GetMapping
    public List<Movie> getAll() {
        return service.getAllMovies();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Movie movie) {
        try {
            return ResponseEntity.ok(service.createMovie(movie));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
