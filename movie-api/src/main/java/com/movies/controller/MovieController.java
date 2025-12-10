package com.movies.controller;

import com.movies.model.Movie;
import com.movies.service.MovieService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movies")
public class MovieController {

    private final MovieService service;

    public MovieController(MovieService service) {
        this.service = service;
    }

    @GetMapping
    public List<Movie> findAll() {
        return service.findAll();
    }

    @PostMapping
    public Movie create(@RequestBody Movie movie) {
        return service.saveMovie(movie);
    }
}