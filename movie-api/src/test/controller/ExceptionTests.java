package com.movies.movie_api.controller;

import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.exception.InvalidRatingException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ExceptionTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void getNonExistentMovie_Returns404() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/movies/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void addInvalidRating_Returns400() throws Exception {
        // First create a movie
        Movie movie = new Movie();
        movie.setTitle("Test Movie");
        movie.setDirector("Test Director");
        movie.setReleaseYear(2023);

        String response = mockMvc.perform(post("/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Movie createdMovie = objectMapper.readValue(response, Movie.class);
        Long movieId = createdMovie.getId();

        // Try to add invalid rating (score 0)
        Rating rating = new Rating();
        rating.setScore(0);
        rating.setComment("Too low");

        mockMvc.perform(post("/movies/{id}/ratings", movieId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(rating)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
