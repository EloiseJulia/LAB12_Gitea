package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import com.movies.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    // Mock Repositories required by CommandLineRunner in MovieApplication
    @MockBean
    private MovieRepository movieRepository;

    @MockBean
    private RatingRepository ratingRepository;

    @Test
    void getAllMovies_ShouldReturnOk() throws Exception {
        MovieResponse movieResponse = new MovieResponse(1L, "Test Movie", "Director", 2023, "Genre", 4.5, 10);
        given(movieService.getAllMovies()).willReturn(Collections.singletonList(movieResponse));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Movie"));
    }

    @Test
    void getMovieById_ShouldReturnOk() throws Exception {
        MovieResponse movieResponse = new MovieResponse(1L, "Test Movie", "Director", 2023, "Genre", 4.5, 10);
        given(movieService.getMovieById(1L)).willReturn(movieResponse);

        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Movie"));
    }
}
