package com.movies.Movie.controller;

import com.movies.Movie.model.Movie;
import com.movies.Movie.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService service;

    @Test
    void getMovies_ShouldReturnList() throws Exception {
        Movie m1 = new Movie(1L, "Test Movie", "Director", 2023, 8.5);
        when(service.getAllMovies()).thenReturn(Arrays.asList(m1));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Movie"));
    }

    @Test
    void createMovie_ShouldReturnCreated() throws Exception {
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"New Movie\",\"director\":\"Me\",\"year\":2023,\"rating\":8.0}"))
                .andExpect(status().isOk());
    }
}