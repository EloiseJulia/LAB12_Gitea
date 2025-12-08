package com.movies.controller;

import com.movies.model.Movie;
import com.movies.service.MovieService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {
    private final MovieService service;

    public MovieController(MovieService service) {
        this.service = service;
    }

    @GetMapping
    public List<Movie> getAll() {
        return service.getAllMovies();
    }

    @PostMapping
    public Movie add(@RequestBody Movie movie) {
        return service.addMovie(movie);
    }
}
