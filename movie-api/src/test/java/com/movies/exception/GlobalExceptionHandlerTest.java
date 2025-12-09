package com.movies.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler Unit Tests")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler globalExceptionHandler;

    @Mock
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        globalExceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("Should handle MovieNotFoundException and return 404")
    void testHandleMovieNotFound() {
        // Arrange
        Long movieId = 1L;
        MovieNotFoundException ex = new MovieNotFoundException(movieId);
        when(request.getRequestURI()).thenReturn("/api/movies/1");

        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleMovieNotFound(ex, request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("Not Found", response.getBody().getError());
        assertEquals("Movie with id 1 not found", response.getBody().getMessage());
        assertEquals("/api/movies/1", response.getBody().getPath());
        assertNotNull(response.getBody().getTimestamp());
    }

    @Test
    @DisplayName("Should handle InvalidRatingException and return 400")
    void testHandleInvalidRating() {
        // Arrange
        String errorMessage = "Stars must be between 1 and 5";
        InvalidRatingException ex = new InvalidRatingException(errorMessage);
        when(request.getRequestURI()).thenReturn("/api/ratings");

        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleInvalidRating(ex, request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Bad Request", response.getBody().getError());
        assertEquals(errorMessage, response.getBody().getMessage());
    }

    @Test
    @DisplayName("Should handle Validation Errors and return 400")
    void testHandleValidationErrors() {
        // Arrange: Mock the complex structure of MethodArgumentNotValidException
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("rating", "stars", "Stars are required");
        
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        
        when(request.getRequestURI()).thenReturn("/api/ratings");

        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleValidationErrors(ex, request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Validation Failed", response.getBody().getError());
        assertTrue(response.getBody().getMessage().contains("Stars are required"));
    }

    @Test
    @DisplayName("Should handle generic Exception and return 500")
    void testHandleGlobalException() {
        // Arrange
        RuntimeException ex = new RuntimeException("Unexpected database error");
        when(request.getRequestURI()).thenReturn("/api/movies");

        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleGlobalException(ex, request);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertEquals("Internal Server Error", response.getBody().getError());
        assertEquals("An unexpected error occurred: Unexpected database error", response.getBody().getMessage());
    }
}