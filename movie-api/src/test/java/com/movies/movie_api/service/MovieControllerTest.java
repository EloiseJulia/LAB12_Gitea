package com.movies.movie_api.controller;

import com.movies.movie_api.dto.MovieResponse;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Collections;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @MockBean
    private MovieRepository movieRepository;

    @Test
    void getAllMovies_ShouldReturnList() throws Exception {
        MovieResponse response = new MovieResponse(1L, "Test Movie", "Director", 2021, "Drama", 4.5, 10);
        given(movieService.getAllMovies()).willReturn(Collections.singletonList(response));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Movie"));
    }

    @Test
    void getMovieById_ShouldReturnMovie() throws Exception {
        MovieResponse response = new MovieResponse(1L, "Test Movie", "Director", 2021, "Drama", 4.5, 10);
        given(movieService.getMovieById(1L)).willReturn(response);

        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Movie"));
    }
}
