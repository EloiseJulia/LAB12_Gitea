package com.example.movie.controller;

import com.example.movie.dto.AddRatingRequest;
import com.example.movie.dto.RatingResponse;
import com.example.movie.repository.MovieRepository;
import com.example.movie.repository.RatingRepository;
import com.example.movie.service.RatingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RatingController.class)
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=none",
    "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration"
})
@WithMockUser
class RatingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RatingService ratingService;
    
    @MockBean
    private MovieRepository movieRepository;
    
    @MockBean
    private RatingRepository ratingRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void addRating_shouldCreateRating() throws Exception {
        // Arrange
        AddRatingRequest request = new AddRatingRequest(1L, "Test User", 5, "Great movie!");
        RatingResponse response = new RatingResponse(1L, "Test User", 5, "Great movie!", LocalDateTime.now());
        
        when(ratingService.addRating(any(AddRatingRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.userName").value("Test User"))
                .andExpect(jsonPath("$.stars").value(5));
    }

    @Test
    void getRatingsByMovie_shouldReturnRatings() throws Exception {
        // Arrange
        List<RatingResponse> ratings = Arrays.asList(
            new RatingResponse(1L, "User1", 4, "Good", LocalDateTime.now()),
            new RatingResponse(2L, "User2", 5, "Excellent", LocalDateTime.now())
        );
        
        when(ratingService.getRatingsByMovieId(1L)).thenReturn(ratings);

        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/1")
                .contentType(MediaType.APPLICATION_JSON)
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[1].id").value(2L));
    }
}