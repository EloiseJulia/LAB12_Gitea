package com.movies.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class IndexController {

    @GetMapping("/")
    public String index() {
        return "=== Movie Rating API is Running ===\n" +
                "API Documentation:\n" +
                "Movie Management: GET/POST/PUT/DELETE /api/movies\n" +
                "Rating Management: GET/POST/PUT/DELETE /api/ratings\n" +
                "Examples:\n" +
                "- Get All Movies: http://192.168.43.21:8080/api/movies\n" +
                "- Get Ratings for Movie 1: http://192.168.43.21:8080/api/ratings/movie/1";
    }
}
