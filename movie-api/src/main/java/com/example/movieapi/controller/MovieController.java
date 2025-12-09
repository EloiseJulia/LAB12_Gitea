package com.example.movieapi.controller;

import com.example.movieapi.entity.Movie;
import com.example.movieapi.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
    public List<Movie> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Movie get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Movie create(@Valid @RequestBody Movie movie) {
        return service.save(movie);
    }

    @PostMapping("/{id}/rate")
    public Movie rate(@PathVariable Long id, @RequestBody RatingRequest request) {
        if (request.rating() < 0 || request.rating() > 10) {
            throw new IllegalArgumentException("Rating must be between 0 and 10");
        }
        return service.rate(id, request.rating());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteById(id);
    }

    record RatingRequest(double rating) {}
}