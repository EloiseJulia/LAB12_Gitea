package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void testGetMovies() throws Exception {
        when(movieService.getAllMovies()).thenReturn(
                List.of(new Movie(1L, "Test Movie", 2025, "Director"))
        );

        mockMvc.perform(get("/api/movies"))
               .andExpect(status().isOk());
    }

    @Test
    void testAddMovie() throws Exception {
        Movie movie = new Movie("Test Movie", 2024, "Dir");
        when(movieService.addMovie(any(Movie.class))).thenReturn(movie);

        mockMvc.perform(post("/api/movies")
                .contentType("application/json")
                .content(mapper.writeValueAsString(movie)))
                .andExpect(status().isOk());
    }
}
