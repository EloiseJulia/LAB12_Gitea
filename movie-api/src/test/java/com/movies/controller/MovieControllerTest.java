package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.service.MovieService;
import com.movies.service.RatingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
class MovieControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private MovieService movieService;
    
    @MockBean
    private RatingService ratingService;
    
    private Movie movie1;
    private Movie movie2;
    
    @BeforeEach
    void setUp() {
        movie1 = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        movie1.setId(1L);
        
        movie2 = new Movie("The Dark Knight", "Christopher Nolan", 2008, "Action");
        movie2.setId(2L);
    }
    
    @Test
    void getAllMovies_ShouldReturnAllMovies() throws Exception {
        List<Movie> movies = Arrays.asList(movie1, movie2);
        when(movieService.getAllMovies()).thenReturn(movies);
        
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Inception"))
                .andExpect(jsonPath("$[1].title").value("The Dark Knight"));
    }
    
    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() throws Exception {
        when(movieService.getMovieById(1L)).thenReturn(movie1);
        
        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.director").value("Christopher Nolan"))
                .andExpect(jsonPath("$.releaseYear").value(2010));
    }
    
    @Test
    void createMovie_WithValidData_ShouldReturnCreatedMovie() throws Exception {
        Movie newMovie = new Movie("Interstellar", "Christopher Nolan", 2014, "Sci-Fi");
        when(movieService.createMovie(any(Movie.class))).thenReturn(newMovie);
        
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newMovie)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Interstellar"));
    }
}
