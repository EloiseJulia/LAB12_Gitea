package com.movies.movieapi.controller;

import com.movies.movieapi.model.Movie;
import com.movies.movieapi.repository.MovieRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Test
    @WithMockUser
    void getAllMoviesReturnsList() throws Exception {
        movieRepository.save(new Movie("Test", "D", 2020, "Drama"));

        mockMvc.perform(get("/api/movies").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteMovieRemovesEntity() throws Exception {
        Movie movie = movieRepository.save(new Movie("Delete", "Director", 2021, "Action"));

        mockMvc.perform(delete("/api/movies/" + movie.getId()))
                .andExpect(status().isNoContent());

        assertThat(movieRepository.findById(movie.getId())).isEmpty();
    }
}
