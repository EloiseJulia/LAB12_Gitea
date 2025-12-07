package com.movies.security;

import com.movies.model.User;
import com.movies.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@DisplayName("Security Tests")
class SecurityTest {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private UserRepository userRepository;

    private User testUser;
    private UserDetails testUserDetails;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("securitytestuser");
        testUser.setPassword("$2a$10$hashedpassword");
        testUser.setRole("USER");
        testUser = userRepository.save(testUser);
        
        // Load UserDetails for the test user
        testUserDetails = userDetailsService.loadUserByUsername(testUser.getUsername());
    }

    // ========== JwtService Tests ==========
    @Test
    @DisplayName("JwtService - should generate token for user")
    void jwtService_GenerateToken() {
        String token = jwtService.generateToken(testUserDetails);
        
        assertNotNull(token);
        assertTrue(token.length() > 0);
        assertTrue(token.contains(".")); // JWT format: header.payload.signature
    }

    @Test
    @DisplayName("JwtService - should extract username from token")
    void jwtService_ExtractUsername() {
        String token = jwtService.generateToken(testUserDetails);
        String extractedUsername = jwtService.extractUsername(token);
        
        assertEquals(testUser.getUsername(), extractedUsername);
    }

    @Test
    @DisplayName("JwtService - should validate valid token")
    void jwtService_ValidateToken_Valid() {
        String token = jwtService.generateToken(testUserDetails);
        
        boolean isValid = jwtService.isTokenValid(token, testUserDetails);
        
        assertTrue(isValid);
    }

    @Test
    @DisplayName("JwtService - should reject token with wrong username")
    void jwtService_ValidateToken_WrongUser() {
        // Create another user
        User anotherUser = new User();
        anotherUser.setUsername("anotheruser");
        anotherUser.setPassword("$2a$10$hashedpassword");
        anotherUser.setRole("USER");
        userRepository.save(anotherUser);
        UserDetails anotherUserDetails = userDetailsService.loadUserByUsername("anotheruser");

        String token = jwtService.generateToken(testUserDetails);
        
        boolean isValid = jwtService.isTokenValid(token, anotherUserDetails);
        
        assertFalse(isValid);
    }

    // ========== CustomUserDetailsService Tests ==========
    @Test
    @DisplayName("CustomUserDetailsService - should load user by username")
    void userDetailsService_LoadUser_Success() {
        UserDetails userDetails = userDetailsService.loadUserByUsername(testUser.getUsername());
        
        assertNotNull(userDetails);
        assertEquals(testUser.getUsername(), userDetails.getUsername());
    }

    @Test
    @DisplayName("CustomUserDetailsService - should throw exception for unknown user")
    void userDetailsService_LoadUser_NotFound() {
        assertThrows(UsernameNotFoundException.class, () -> {
            userDetailsService.loadUserByUsername("nonexistentuser");
        });
    }

    // ========== Token Format Tests ==========
    @Test
    @DisplayName("JWT Token - should have three parts")
    void jwtToken_Format() {
        String token = jwtService.generateToken(testUserDetails);
        String[] parts = token.split("\\.");
        
        assertEquals(3, parts.length, "JWT should have 3 parts: header.payload.signature");
    }

    @Test
    @DisplayName("JWT Token - different users should get different tokens")
    void jwtToken_DifferentForDifferentUsers() {
        User user2 = new User();
        user2.setUsername("user2test");
        user2.setPassword("$2a$10$hashedpassword");
        user2.setRole("USER");
        userRepository.save(user2);
        UserDetails user2Details = userDetailsService.loadUserByUsername("user2test");
        
        String token1 = jwtService.generateToken(testUserDetails);
        String token2 = jwtService.generateToken(user2Details);
        
        assertNotEquals(token1, token2);
    }

    @Test
    @DisplayName("JWT Token - same user at different times gets different tokens")
    void jwtToken_DifferentEachTime() throws InterruptedException {
        String token1 = jwtService.generateToken(testUserDetails);
        Thread.sleep(1100); // JWT uses seconds, so wait at least 1 second
        String token2 = jwtService.generateToken(testUserDetails);
        
        // Tokens should be different due to different timestamps
        assertNotEquals(token1, token2);
    }
}
