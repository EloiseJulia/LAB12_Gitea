package com.movies.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/debug")
public class DebugController {

    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    @GetMapping("/check")
    public String check() {
        return "Application is running";
    }
}