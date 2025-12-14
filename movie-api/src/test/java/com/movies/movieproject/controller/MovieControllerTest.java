package com.movies.movieproject.controller;

import com.movies.movieproject.dto.AddRatingRequest;
import com.movies.movieproject.model.Movie;
import com.movies.movieproject.repository.MovieRepository;
import com.movies.movieproject.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("MovieController Integration Tests")
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Movie testMovie;

    @BeforeEach
    void setUp() {
        ratingRepository.deleteAll();
        movieRepository.deleteAll();

        testMovie = new Movie();
        testMovie.setTitle("Interstellar");
        testMovie.setDirector("Christopher Nolan");
        testMovie.setReleaseYear(2014);
        testMovie.setGenre("Sci-Fi");
        testMovie.setCreatedAt(LocalDateTime.now());
        testMovie.setUpdatedAt(LocalDateTime.now());
        testMovie = movieRepository.save(testMovie);
    }

    @Test
    @DisplayName("Should get all movies successfully")
    void testGetAllMovies() throws Exception {
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Interstellar")))
                .andExpect(jsonPath("$[0].director", is("Christopher Nolan")))
                .andExpect(jsonPath("$[0].releaseYear", is(2014)))
                .andExpect(jsonPath("$[0].genre", is("Sci-Fi")));
    }

    @Test
    @DisplayName("Should get movie by ID successfully")
    void testGetMovieById() throws Exception {
        mockMvc.perform(get("/api/movies/{id}", testMovie.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(testMovie.getId().intValue())))
                .andExpect(jsonPath("$.title", is("Interstellar")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")))
                .andExpect(jsonPath("$.releaseYear", is(2014)));
    }

    @Test
    @DisplayName("Should return 404 when movie not found")
    void testGetMovieByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/movies/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Movie with id 999 not found")));
    }

    @Test
    @DisplayName("Should add rating to movie successfully")
    void testAddRating() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(testMovie.getId());
        request.setUserName("TestUser");
        request.setStars(5);
        request.setComment("Excellent movie!");

        mockMvc.perform(post("/api/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.userName", is("TestUser")))
                .andExpect(jsonPath("$.stars", is(5)))
                .andExpect(jsonPath("$.comment", is("Excellent movie!")));
    }

    @Test
    @DisplayName("Should get ratings for a movie")
    void testGetRatingsForMovie() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(testMovie.getId());
        request.setUserName("TestUser");
        request.setStars(4);
        request.setComment("Good movie!");

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/ratings/movie/{movieId}", testMovie.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].userName", is("TestUser")))
                .andExpect(jsonPath("$[0].stars", is(4)));
    }
}