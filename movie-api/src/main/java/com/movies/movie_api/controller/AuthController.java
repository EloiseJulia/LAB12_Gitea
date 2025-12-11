package com.movies.movie_api.controller;

import com.movies.movie_api.dto.AuthRequest;
import com.movies.movie_api.dto.AuthResponse;
import com.movies.movie_api.security.CustomUserDetailsService;
import com.movies.movie_api.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Authentication Controller
 * Handles user authentication and JWT token generation
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "JWT authentication endpoints")
public class AuthController {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    public AuthController(JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Login endpoint - generates JWT token for valid credentials
     */
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and receive JWT token")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest authRequest) {

        // Validate credentials
        if (userDetailsService.validateCredentials(authRequest.getUsername(), authRequest.getPassword())) {
            // Generate JWT token
            String token = jwtUtil.generateToken(authRequest.getUsername());

            AuthResponse response = new AuthResponse(
                    token,
                    authRequest.getUsername(),
                    "Login successful");

            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message", "Invalid username or password",
                            "timestamp", java.time.LocalDateTime.now()));
        }
    }

    /**
     * Demo endpoint - shows available test users
     */
    @GetMapping("/demo-users")
    @Operation(summary = "Get demo users", description = "List available demo users for testing")
    public ResponseEntity<?> getDemoUsers() {
        return ResponseEntity.ok(Map.of(
                "message", "Available demo users for testing",
                "users", java.util.List.of(
                        Map.of("username", "admin", "password", "admin123"),
                        Map.of("username", "user", "password", "user123"),
                        Map.of("username", "demo", "password", "demo123")),
                "note", "Use /auth/login to get JWT token"));
    }
}
