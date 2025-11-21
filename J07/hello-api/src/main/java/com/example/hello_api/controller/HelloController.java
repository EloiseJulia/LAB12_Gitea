package com.example.hello_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello! Your first REST API is working! 🎉";
    }

    @GetMapping("/")
    public String home() {
        return "Welcome to your REST API! Try /hello endpoint.";
    }
}