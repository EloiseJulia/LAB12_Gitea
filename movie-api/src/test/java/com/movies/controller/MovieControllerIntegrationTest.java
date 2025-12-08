package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.AddRatingRequest;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MovieControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private MovieRepository movieRepository;
    
    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();
        
        Movie movie = new Movie();
        movie.setTitle("Integration Test Movie");
        movie.setDirector("Integration Director");
        movie.setReleaseYear(2023);
        movie.setGenre("Test");
        movieRepository.save(movie);
    }
    
    @Test
    @DisplayName("Should return all movies")
    void getAllMovies_ShouldReturnMovies() throws Exception {
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Integration Test Movie")));
    }
    
    @Test
    @DisplayName("Should return 404 for invalid URL")
    void invalidUrl_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/invalid"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    @DisplayName("Should handle malformed JSON gracefully")
    void malformedJson_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{malformed json}"))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    @DisplayName("Should return movies by genre")
    void getMoviesByGenre_ShouldReturnFilteredMovies() throws Exception {
        Movie dramaMovie = new Movie();
        dramaMovie.setTitle("Drama Movie");
        dramaMovie.setDirector("Drama Director");
        dramaMovie.setReleaseYear(2022);
        dramaMovie.setGenre("Drama");
        movieRepository.save(dramaMovie);
        
        mockMvc.perform(get("/api/movies/genre/Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].genre", is("Test")));
    }
}