package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.entity.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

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
    private MovieRepository movieRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private Movie testMovie;
    
    @BeforeEach
    void setUp() {
        // Clear database before each test to avoid conflicts
        movieRepository.deleteAll();
        
        // Create test movie - using The Matrix as example
        testMovie = new Movie();
        testMovie.setTitle("The Matrix");
        testMovie.setDirector("Wachowski Brothers");
        testMovie.setReleaseDate(LocalDate.of(1999, 3, 31));
        testMovie.setDescription("A computer hacker learns about the true nature of reality");
        testMovie = movieRepository.save(testMovie);
    }
    
    @Test
    void testCreateMovie_Integration_ShouldPersistToDatabase() throws Exception {
        // Arrange - create a new movie
        Movie newMovie = new Movie();
        newMovie.setTitle("Inception");
        newMovie.setDirector("Christopher Nolan");
        newMovie.setReleaseDate(LocalDate.of(2010, 7, 16));
        newMovie.setDescription("A mind-bending thriller");
        
        // Act & Assert - POST request and verify response
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newMovie)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.director").value("Christopher Nolan"));
        
        // Verify movie was actually saved to database
        assert movieRepository.findByTitleContainingIgnoreCase("Inception").size() == 1;
    }
    
    @Test
    void testGetAllMovies_Integration_ShouldReturnPersistedMovies() throws Exception {
        // Arrange - testMovie already saved in setUp
        
        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(testMovie.getId()))
                .andExpect(jsonPath("$[0].title").value("The Matrix"))
                .andExpect(jsonPath("$[0].director").value("Wachowski Brothers"));
    }
    
    @Test
    void testGetMovieById_Integration_ShouldReturnPersistedMovie() throws Exception {
        // Arrange - testMovie already saved in setUp
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/" + testMovie.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testMovie.getId()))
                .andExpect(jsonPath("$.title").value("The Matrix"))
                .andExpect(jsonPath("$.director").value("Wachowski Brothers"));
    }
    
    @Test
    void testUpdateMovie_Integration_ShouldUpdatePersistedMovie() throws Exception {
        // Arrange
        Movie updatedMovie = new Movie();
        updatedMovie.setTitle("The Matrix Reloaded");
        updatedMovie.setDescription("Updated description");
        
        // Act & Assert
        mockMvc.perform(put("/api/movies/" + testMovie.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedMovie)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("The Matrix Reloaded"));
        
        // Verify movie was updated in database
        Movie persistedMovie = movieRepository.findById(testMovie.getId()).orElseThrow();
        assert persistedMovie.getTitle().equals("The Matrix Reloaded");
    }
    
    @Test
    void testDeleteMovie_Integration_ShouldRemoveFromDatabase() throws Exception {
        // Arrange - testMovie already saved in setUp
        Long movieId = testMovie.getId();
        
        // Act & Assert
        mockMvc.perform(delete("/api/movies/" + movieId))
                .andExpect(status().isNoContent());
        
        // Verify movie was deleted from database
        assert movieRepository.findById(movieId).isEmpty();
    }
}

