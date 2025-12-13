package com.example.movieapi;

import com.example.movieapi.entity.Movie;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MovieApiApplicationTests {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;

    private static Long movieId;

    @Test @Order(1)
    void shouldCreateMovie() throws Exception {
        Movie m = new Movie();
        m.setTitle("Dune: Part Two");
        m.setYear(2024);
        m.setDescription("Paul Atreides unites with Chani and the Fremen");

        String resp = mvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(m)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Movie created = mapper.readValue(resp, Movie.class);
        movieId = created.getId();
        Assertions.assertNotNull(movieId);
    }

    @Test @Order(2)
    void shouldRateMovieSuccessfully() throws Exception {
        mvc.perform(post("/api/movies/" + movieId + "/rate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"rating\":8.5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(8.5));
    }

    @Test @Order(3)
    void shouldRejectInvalidRatingBelowZero() throws Exception {
        mvc.perform(post("/api/movies/" + movieId + "/rate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"rating\":-1}"))
                .andExpect(status().isBadRequest());   // BONUS: Error scenario - negative rating
    }

    @Test @Order(4)
    void shouldRejectInvalidRatingAboveTen() throws Exception {
        mvc.perform(post("/api/movies/" + movieId + "/rate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"rating\":11}"))
                .andExpect(status().isBadRequest());   // BONUS: Error scenario - rating > 10
    }

    @Test @Order(5)
    void shouldReturnNotFoundForNonExistentMovie() throws Exception {
        mvc.perform(get("/api/movies/999999"))
                .andExpect(status().isNotFound());    // BONUS: Error scenario - movie not found
    }

    @Test @Order(6)
    void shouldListMovies() throws Exception {
        mvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Dune: Part Two"));
    }
}