package com.movies.movie_api.controller;

import com.movies.movie_api.entity.Movie;
import com.movies.movie_api.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @Test
    void shouldReturnAllMovies() throws Exception {
        Movie movie = new Movie(1L, "Inception", "Nolan", 2010);
        given(movieService.getAllMovies()).willReturn(Arrays.asList(movie));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Inception"));
    }

    @Test
    void shouldAddMovie() throws Exception {
        Movie movie = new Movie(1L, "New Movie", "Director", 2023);
        given(movieService.addMovie(any(Movie.class))).willReturn(movie);

        // 发送 POST 请求
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"New Movie\",\"director\":\"Director\",\"releaseYear\":2023}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Movie"));
    }
}