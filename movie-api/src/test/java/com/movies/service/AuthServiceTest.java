package com.movies.service;

import com.movies.dto.AuthRequest;
import com.movies.dto.AuthResponse;
import com.movies.model.User;
import com.movies.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    // ========== Registration Tests ==========
    @Test
    @DisplayName("Register - should register new user successfully")
    void register_Success() {
        AuthRequest request = new AuthRequest("newuser", "password123");
        
        AuthResponse response = authService.register(request);
        
        assertNotNull(response.getToken());
        assertEquals("newuser", response.getUsername());
        assertTrue(response.getMessage().contains("successful"));
    }

    @Test
    @DisplayName("Register - should fail when username already exists")
    void register_DuplicateUsername() {
        // Register first user
        AuthRequest request1 = new AuthRequest("existinguser", "password123");
        authService.register(request1);
        
        // Try to register with same username
        AuthRequest request2 = new AuthRequest("existinguser", "differentpassword");
        AuthResponse response = authService.register(request2);
        
        assertNull(response.getToken());
        assertTrue(response.getMessage().toLowerCase().contains("exists") || 
                   response.getMessage().toLowerCase().contains("taken"));
    }

    @Test
    @DisplayName("Register - should encrypt password")
    void register_PasswordEncryption() {
        AuthRequest request = new AuthRequest("encrypttest", "plainpassword");
        authService.register(request);
        
        User savedUser = userRepository.findByUsername("encrypttest").orElse(null);
        
        assertNotNull(savedUser);
        assertNotEquals("plainpassword", savedUser.getPassword()); // Should be encrypted
        assertTrue(passwordEncoder.matches("plainpassword", savedUser.getPassword()));
    }

    // ========== Login Tests ==========
    @Test
    @DisplayName("Login - should login successfully with correct credentials")
    void login_Success() {
        // Register user first
        AuthRequest registerRequest = new AuthRequest("loginuser", "password123");
        authService.register(registerRequest);
        
        // Login
        AuthRequest loginRequest = new AuthRequest("loginuser", "password123");
        AuthResponse response = authService.login(loginRequest);
        
        assertNotNull(response.getToken());
        assertEquals("loginuser", response.getUsername());
    }

    @Test
    @DisplayName("Login - should fail with wrong password")
    void login_WrongPassword() {
        // Register user first
        AuthRequest registerRequest = new AuthRequest("wrongpwuser", "correctpassword");
        authService.register(registerRequest);
        
        // Try login with wrong password
        AuthRequest loginRequest = new AuthRequest("wrongpwuser", "wrongpassword");
        AuthResponse response = authService.login(loginRequest);
        
        assertNull(response.getToken());
        assertTrue(response.getMessage().toLowerCase().contains("invalid") || 
                   response.getMessage().toLowerCase().contains("incorrect"));
    }

    @Test
    @DisplayName("Login - should fail with non-existent user")
    void login_UserNotFound() {
        AuthRequest request = new AuthRequest("nonexistent", "password123");
        AuthResponse response = authService.login(request);
        
        assertNull(response.getToken());
    }

    // ========== Token Generation Tests ==========
    @Test
    @DisplayName("Register and Login - should return valid JWT tokens")
    void tokens_AreValid() {
        AuthRequest request = new AuthRequest("tokenuser", "password123");
        AuthResponse registerResponse = authService.register(request);
        AuthResponse loginResponse = authService.login(request);
        
        // Both should have tokens
        assertNotNull(registerResponse.getToken());
        assertNotNull(loginResponse.getToken());
        
        // Tokens should be in JWT format (3 parts separated by dots)
        assertEquals(3, registerResponse.getToken().split("\\.").length);
        assertEquals(3, loginResponse.getToken().split("\\.").length);
    }
}
