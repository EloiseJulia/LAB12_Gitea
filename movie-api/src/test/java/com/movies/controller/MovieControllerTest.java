package com.movies.controller;

import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
@DisplayName("MovieController Integration Tests")
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    private Movie savedMovie;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        savedMovie = movieRepository.save(movie);
    }

    @Test
    @DisplayName("Integration: Should return all movies")
    void testGetAllMovies() throws Exception {
        movieRepository.save(new Movie("Interstellar", "Christopher Nolan", 2014, "Sci-Fi"));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", notNullValue()));
    }

    @Test
    @DisplayName("Integration: Should return movie by ID")
    void testGetMovieById() throws Exception {
        mockMvc.perform(get("/api/movies/{id}", savedMovie.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(savedMovie.getId().intValue())))
                .andExpect(jsonPath("$.title", is("Inception")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")))
                .andExpect(jsonPath("$.genre", is("Sci-Fi")));
    }

    @Test
    @DisplayName("Error Case: Should return 404 when movie ID does not exist")
    void testGetMovieById_NotFound() throws Exception {
        Long nonExistentId = 9999L;

        mockMvc.perform(get("/api/movies/{id}", nonExistentId))
                .andExpect(status().isNotFound()); 

    }
}