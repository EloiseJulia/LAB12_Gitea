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
        // 使用明显不存在的ID
        long nonExistentId = 999999L;
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}", nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Movie with id " + nonExistentId + " not found"));
    }
    
    @Test
    void addRatingWithInvalidData_ShouldReturnBadRequest() throws Exception {
        // 先创建一个电影
        // 这里我们不需要实际创建，因为测试会失败在验证阶段
        
        // Act & Assert - 使用无效的数据
        String invalidJson = "{\"movieId\":null,\"userName\":\"A\",\"stars\":6}";
        
        mockMvc.perform(post("/api/ratings")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}