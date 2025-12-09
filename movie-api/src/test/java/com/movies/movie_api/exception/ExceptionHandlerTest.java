package com.movies.movie_api.exception;

import com.movies.movie_api.dto.request.AddRatingRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testInvalidRatingException_ReturnsBadRequest() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("JD");
        request.setStars(6); // Invalid rating

        // 注意这里访问 "/ratings"，和 Controller 保持一致
        mockMvc.perform(post("/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testMovieNotFoundException_ReturnsNotFound() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(999L);
        request.setUserName("Jane");
        request.setStars(5);

        mockMvc.perform(post("/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }
}
