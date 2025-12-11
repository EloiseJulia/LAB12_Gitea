package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();
    }

    @Test
    public void shouldReturnOkWhenGettingMovies() throws Exception {
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    public void shouldReturnOkWhenAddingMovie() throws Exception {
        Movie movie = new Movie();
        movie.setTitle("Inception");
        movie.setDirector("Nolan");
        movie.setYear(2010);
        movie.setGenre("Sci-Fi");

        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Inception"));
    }

    @Test
    public void shouldReturnOkWhenGettingRatings() throws Exception {
        // Arrange
        Movie movie = new Movie();
        movie.setTitle("The Matrix");
        movieRepository.save(movie);

        // Act & Assert
        mockMvc.perform(get("/api/movies/" + movie.getId() + "/ratings")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    public void shouldReturn404WhenAddingRatingToNonExistentMovie() throws Exception {
        Rating rating = new Rating();
        rating.setScore(5);
        rating.setComment("Great!");

        mockMvc.perform(post("/api/movies/9999/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(rating)))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldReturn400WhenAddingInvalidRating() throws Exception {
        Movie movie = new Movie();
        movie.setTitle("Test Movie");
        movieRepository.save(movie);

        Rating rating = new Rating();
        rating.setScore(-1); // Invalid
        rating.setComment("Bad!");

        mockMvc.perform(post("/api/movies/" + movie.getId() + "/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(rating)))
                .andExpect(status().isBadRequest());
    }
}
