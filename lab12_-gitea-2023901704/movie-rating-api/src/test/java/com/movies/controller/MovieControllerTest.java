package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @Test
    void shouldReturnAllMovies() throws Exception {
        // Arrange
        MovieResponse movie1 = new MovieResponse(1L, "Inception", "Nolan", 2010, "Sci-Fi", 5.0, 100);
        
        given(movieService.getAllMovies()).willReturn(Collections.singletonList(movie1));

        // Act & Assert
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Inception"))
                .andExpect(jsonPath("$[0].director").value("Nolan"))
                .andExpect(jsonPath("$[0].releaseYear").value(2010));
    }

    @Test
    void shouldReturnMovieById() throws Exception {
        // Arrange
        Long movieId = 1L;
        MovieResponse movie = new MovieResponse(movieId, "Dune", "Villeneuve", 2021, "Sci-Fi", 4.8, 50);

        given(movieService.getMovieById(movieId)).willReturn(movie);

        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}", movieId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dune"))
                .andExpect(jsonPath("$.genre").value("Sci-Fi"))
                .andExpect(jsonPath("$.averageRating").value(4.8));
    }
}