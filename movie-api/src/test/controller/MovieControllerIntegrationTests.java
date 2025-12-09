package com.movies.movie_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.movie_api.model.Movie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class MovieControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void createMovie_ReturnsCreated() throws Exception {
        // Arrange
        Movie movie = new Movie();
        movie.setTitle("The Shawshank Redemption");
        movie.setDirector("Frank Darabont");
        movie.setReleaseYear(1994);

        // Act & Assert
        mockMvc.perform(post("/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("The Shawshank Redemption"))
                .andExpect(jsonPath("$.director").value("Frank Darabont"));
    }

    @Test
    public void getMovieById_ReturnsMovie() throws Exception {
        // First create a movie
        Movie movie = new Movie();
        movie.setTitle("The Godfather");
        movie.setDirector("Francis Ford Coppola");
        movie.setReleaseYear(1972);

        String response = mockMvc.perform(post("/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Movie createdMovie = objectMapper.readValue(response, Movie.class);
        Long movieId = createdMovie.getId();

        // Then retrieve it
        mockMvc.perform(get("/movies/{id}", movieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(movieId))
                .andExpect(jsonPath("$.title").value("The Godfather"));
    }
}