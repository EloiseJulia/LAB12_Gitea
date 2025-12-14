package com.movies.movie_api.controller;

import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.service.MovieService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    /**
     * GET /movies
     * 返回所有电影
     */
    @GetMapping
    public List<Movie> getAllMovies() {
        return movieService.getAllMovies();
    }

    /**
     * POST /movies
     * 新增电影
     * *** 修正: 直接传递 Movie 实体给 Service ***
     */
    @PostMapping
    public Movie createMovie(@RequestBody Movie movie) {
        return movieService.createMovie(movie); // <-- 修正后的调用
    }
}
