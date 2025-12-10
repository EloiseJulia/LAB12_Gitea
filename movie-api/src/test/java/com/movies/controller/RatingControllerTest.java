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
@AutoConfigureMockMvc(addFilters = false)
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
        ratingRepository.deleteAll();
        movieRepository.deleteAll();
        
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
                .andExpect(jsonPath("$.stars", is(5)));
    }

    @Test
    @DisplayName("Error Case: Should return 404 when adding rating to non-existent movie")
    void testAddRating_MovieNotFound() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(9999L);
        request.setUserName("LostUser");
        request.setStars(3);

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Edge Case: Should return 400 when stars are less than 1")
    void testAddRating_StarsTooLow() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(savedMovie.getId());
        request.setUserName("Hater");
        request.setStars(0);
        request.setComment("Terrible");

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Edge Case: Should return 400 when stars are more than 5")
    void testAddRating_StarsTooHigh() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(savedMovie.getId());
        request.setUserName("Fanboy");
        request.setStars(6);
        request.setComment("Too good");

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Edge Case: Should return 400 when username is empty")
    void testAddRating_EmptyUsername() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(savedMovie.getId());
        request.setUserName("");
        request.setStars(3);

        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Edge Case: Should return 400 when comment exceeds 500 chars")
    void testAddRating_CommentTooLong() throws Exception {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(savedMovie.getId());
        request.setUserName("Spammer");
        request.setStars(3);

        String longComment = "a".repeat(501); 
        request.setComment(longComment);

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