package com.movies.controller;

import com.movies.Movie;
import com.movies.MovieService;
import com.movies.MovieController;
import com.movies.service.RatingsService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovieController.class)
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @MockBean
    private RatingsService ratingsService;

    @Test
    public void testGetMovies() throws Exception {
        when(movieService.getAllMovies()).thenReturn(List.of());

        mockMvc.perform(get("/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    public void testCreateMovie() throws Exception {
        Movie movie = new Movie();
        movie.setTitle("Inception");
        movie.setDirector("Nolan");

        when(movieService.addMovie(any(Movie.class))).thenReturn(movie);

        mockMvc.perform(post("/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Inception\", \"director\":\"Nolan\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Inception"));
    }

    @Test
    public void testRateMovie() throws Exception {
        Movie movie = new Movie();
        movie.setId(1L);
        movie.setTitle("Inception");
        movie.setRating(9.0);

        when(ratingsService.updateRating(eq(1L), eq(9.0))).thenReturn(movie);

        mockMvc.perform(put("/movies/1/rate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"rating\": 9.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(9.0));
    }
}