package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.AddRatingRequest;
import com.movies.model.Movie;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("RatingController Integration Tests")
class RatingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Movie savedMovie;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();
        ratingRepository.deleteAll();
        
        Movie movie = new Movie("The Dark Knight", "Christopher Nolan", 2008, "Action");
        savedMovie = movieRepository.save(movie);
    }

    @Test
    @DisplayName("Integration: Should add a new rating successfully")
    void testAddRating_Success() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(savedMovie.getId());
        request.setUserName("BatFan");
        request.setStars(5);
        request.setComment("The best movie ever!");

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userName", is("BatFan")))
                .andExpect(jsonPath("$.stars", is(5)))
                .andExpect(jsonPath("$.comment", is("The best movie ever!")));
    }

    @Test
    @DisplayName("Error Case: Should return 404 when adding rating to non-existent movie")
    void testAddRating_MovieNotFound() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(9999L); // ID 不存在
        request.setUserName("LostUser");
        request.setStars(1);
        request.setComment("Where is the movie?");

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Integration: Should validate input (Bad Request) when stars are invalid")
    void testAddRating_ValidationFailure() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(savedMovie.getId());
        request.setUserName("Hater");
        request.setStars(10); // 无效数据：最大是 5
        request.setComment("Bad rating");

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest()); 

    }

    @Test
    @DisplayName("Integration: Should get ratings for a movie")
    void testGetRatingsByMovie() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(savedMovie.getId());
        request.setUserName("Joker");
        request.setStars(5);
        request.setComment("Why so serious?");
        
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/ratings/movie/{movieId}", savedMovie.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].userName", is("Joker")));
    }
}