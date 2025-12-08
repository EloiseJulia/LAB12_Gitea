package com.movies.controller;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.MovieResponse;
import com.movies.dto.RatingResponse;
import com.movies.model.Movie;
import com.movies.service.MovieService;
import com.movies.service.RatingService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MovieController {
    private final MovieService movieService;
    private final RatingService ratingService;

    public MovieController(MovieService movieService, RatingService ratingService) {
        this.movieService = movieService;
        this.ratingService = ratingService;
    }

    @GetMapping("/movies")
    public List<MovieResponse> getAllMovies() {
        return movieService.getAllMovies();
    }

    @GetMapping("/movies/{id}")
    public MovieResponse getMovie(@PathVariable Long id) {
        return movieService.getMovieResponseById(id);
    }

    @PostMapping("/movies")
    public MovieResponse addMovie(@RequestBody Movie movie) {
        return movieService.addMovie(movie);
    }

    @PostMapping("/ratings")
    public RatingResponse addRating(@RequestBody AddRatingRequest request) {
        return ratingService.addRating(request);
    }

    @GetMapping("/ratings/movie/{movieId}")
    public List<RatingResponse> getMovieRatings(@PathVariable Long movieId) {
        return ratingService.getRatingsForMovie(movieId);
    }
    
    @GetMapping("/movies/{id}/average")
    public Double getAverage(@PathVariable Long id) {
        return movieService.getAverageRating(id);
    }
}