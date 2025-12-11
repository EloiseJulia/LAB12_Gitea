package com.movies.controller;

import com.movies.dto.LoginRequest;
import com.movies.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User Registration and Login Authentication")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Register New User", description = "Create a new user account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "User registration successful"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters or username already exists"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody LoginRequest req) {
        authService.register(req);
        return ResponseEntity.status(201).build();
    }

    @Operation(summary = "User Login", description = "Log in the user and obtain a JWT token")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Login successful, returning JWT token"),
        @ApiResponse(responseCode = "401", description = "Incorrect username or password"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest req) throws Exception {
        String token = authService.login(req);
        return ResponseEntity.ok(new TokenResponse(token));
    }

    public static class TokenResponse {
        private final String token;
        public TokenResponse(String token) { this.token = token; }
        public String getToken() { return token; }
    }
}