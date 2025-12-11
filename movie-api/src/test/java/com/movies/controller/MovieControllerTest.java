package com.movies.controller;

import com.movies.config.TestSecurityConfig;
import com.movies.dto.AddRatingRequest;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional 
@ActiveProfiles("test")
@Import(TestSecurityConfig.class)
class MovieControllerITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MovieRepository movieRepository;

    @Test
    void return404WhenMovieNotFound() throws Exception {
        mockMvc.perform(get("/api/movies/{id}", 999))
               .andExpect(status().isNotFound())
               .andExpect(jsonPath("$.message").value("Movie with id 999 not found"));
    }

    @Test
    void addRatingReturns201() throws Exception {
        Movie movie = movieRepository.save(
                new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));

        String body = objectMapper.writeValueAsString(
                new AddRatingRequest(movie.getId(), "Alice", 5, "Mind-blowing"));

        mockMvc.perform(post("/api/ratings")
                       .contentType(MediaType.APPLICATION_JSON)
                       .content(body))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.stars").value(5))
               .andExpect(jsonPath("$.userName").value("Alice"));
    }

    @Test
    void getAllMoviesReturns200() throws Exception {
        movieRepository.deleteAll();

        movieRepository.save(new Movie("Movie A", "Director A", 2020, "Action"));
        movieRepository.save(new Movie("Movie B", "Director B", 2021, "Drama"));

        mockMvc.perform(get("/api/movies"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$").isArray())
               .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getMovieByIdReturns200() throws Exception {
        Movie movie = movieRepository.save(
                new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi"));

        mockMvc.perform(get("/api/movies/{id}", movie.getId()))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(movie.getId()))
               .andExpect(jsonPath("$.title").value("Inception"))
               .andExpect(jsonPath("$.director").value("Christopher Nolan"));
    }
    
    @Test
    void getAverageRatingReturnsCorrectValue() throws Exception {
        Movie movie = movieRepository.save(
                new Movie("Test Movie", "Test Director", 2020, "Test"));

        mockMvc.perform(get("/api/movies/{id}/average", movie.getId()))
               .andExpect(status().isOk())
               .andExpect(content().string(""));
    }

    
    @Test
    void healthEndpointReturns200() throws Exception {
        mockMvc.perform(get("/health"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.status").value("UP"))
               .andExpect(jsonPath("$.service").value("Movie Rating API"));
    }

}