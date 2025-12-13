package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
class MovieControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private MovieService movieService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private MovieResponse testMovie;
    
    @BeforeEach
    void setUp() {
        testMovie = new MovieResponse();
        testMovie.setId(1L);
        testMovie.setTitle("The Shawshank Redemption");
        testMovie.setDirector("Frank Darabont");
        testMovie.setReleaseYear(1994);
        testMovie.setGenre("Drama");
        testMovie.setAverageRating(9.3);
        testMovie.setTotalRatings(100);
    }
    
    @Test
    void getAllMovies_ShouldReturnAllMovies() throws Exception {
        // Arrange
        when(movieService.getAllMovies()).thenReturn(List.of(testMovie));
        
        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("The Shawshank Redemption"))
                .andExpect(jsonPath("$[0].director").value("Frank Darabont"));
        
        verify(movieService, times(1)).getAllMovies();
    }
    
    @Test
    void getMovieById_ShouldReturnMovie_WhenIdExists() throws Exception {
        // Arrange
        when(movieService.getMovieById(1L)).thenReturn(testMovie);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("The Shawshank Redemption"))
                .andExpect(jsonPath("$.director").value("Frank Darabont"));
        
        verify(movieService, times(1)).getMovieById(1L);
    }
    
    @Test
    void getAverageRating_ShouldReturnAverage() throws Exception {
        // Arrange
        when(movieService.getAverageRating(1L)).thenReturn(9.3);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/1/average"))
                .andExpect(status().isOk())
                .andExpect(content().string("9.3"));
        
        verify(movieService, times(1)).getAverageRating(1L);
    }
    
    @Test
    void getMovieById_ShouldReturn404_WhenIdDoesNotExist() throws Exception {
        // Arrange
        when(movieService.getMovieById(99L))
            .thenThrow(new com.movies.exception.MovieNotFoundException(99L));
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }
}