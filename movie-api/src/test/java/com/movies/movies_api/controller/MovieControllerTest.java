package com.movies.movies_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.movies_api.dto.AddRatingRequest;
import com.movies.movies_api.model.Movie;
import com.movies.movies_api.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();
        movieRepository.save(new Movie("Test Movie", "Test Director", 2024, "Drama"));
    }

    @Test
    void shouldGetAllMovies() throws Exception {
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Test Movie"));
    }

    @Test
    void shouldAddRating() throws Exception {
        Movie savedMovie = movieRepository.findAll().get(0);

        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(savedMovie.getId());
        request.setUserName("IntegrationTester");
        request.setStars(5);
        request.setComment("Great!");

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userName").value("IntegrationTester"))
                .andExpect(jsonPath("$.stars").value(5));
    }

    @Test
    void shouldReturn404_WhenMovieNotFound() throws Exception {
        mockMvc.perform(get("/api/movies/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void shouldReturn400_WhenValidationFails() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("");
        request.setStars(6);

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("userName: Username cannot be empty")))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("stars: Stars must be at most 5")));
    }
}