package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.AddRatingRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ErrorScenarioTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    @DisplayName("Should return 400 for malformed JSON")
    void malformedJson_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{malformed json}"))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("Should return 404 for non-existent endpoint")
    void nonExistentEndpoint_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/nonexistent"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    @DisplayName("Should return 400 for negative movie ID")
    void getMovieById_WithNegativeId_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/movies/-1"))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("Should return 400 for negative movie ID in ratings endpoint")
    void getRatingsByMovie_WithNegativeMovieId_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/ratings/movie/-1"))
                .andExpect(status().isBadRequest());
    }
}