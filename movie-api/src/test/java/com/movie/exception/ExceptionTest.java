package com.movie.exception;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ExceptionTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void getNonExistentMovie_ShouldReturnNotFoundError() throws Exception {
        long nonExistentId = 999999L;
        
        mockMvc.perform(get("/api/movies/{id}", nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Movie with id " + nonExistentId + " not found"));
    }
    
    @Test
    void addRatingWithInvalidData_ShouldReturnBadRequest() throws Exception {
        String invalidJson = "{\"movieId\":null,\"userName\":\"A\",\"stars\":6}";
        
        mockMvc.perform(post("/api/ratings")
                .contentType(java.util.Objects.requireNonNull(
        org.springframework.http.MediaType.APPLICATION_JSON))
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}