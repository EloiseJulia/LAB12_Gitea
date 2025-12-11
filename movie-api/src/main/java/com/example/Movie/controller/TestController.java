package com.example.Movie.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {
    
    @GetMapping("/")
    public String home() {
        return "Movie API is running! Use /api/movies to access movies.";
    }
    
    @GetMapping("/test")
    public String test() {
        return "Test endpoint - no authentication required";
    }
    
    @GetMapping("/api/public/test")
    public String publicTest() {
        return "Public API endpoint";
    }
}