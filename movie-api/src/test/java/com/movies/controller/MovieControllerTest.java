package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.movies.dto.MovieResponse;
import com.movies.service.MovieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private MovieService movieService;
    
    private ObjectMapper objectMapper;
    
    @Autowired
    private WebApplicationContext webApplicationContext;
    
    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        JavaTimeModule timeModule = new JavaTimeModule();
        timeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        objectMapper.registerModule(timeModule);
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }
    
    @Test
    void getAllMovies_shouldReturnListOfMovies() throws Exception {
        // Arrange
        MovieResponse movie1 = new MovieResponse(1L, "Inception", "Christopher Nolan", 2010, "Sci-Fi", 4.5, 10);
        MovieResponse movie2 = new MovieResponse(2L, "The Godfather", "Francis Ford Coppola", 1972, "Drama", 4.8, 15);
        
        when(movieService.getAllMovies()).thenReturn(Arrays.asList(movie1, movie2));
        
        // Act & Assert
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Inception"))
                .andExpect(jsonPath("$[1].title").value("The Godfather"));
    }
    
    @Test
    void getMovieById_shouldReturnMovieWhenExists() throws Exception {
        // Arrange
        MovieResponse movie = new MovieResponse(1L, "Amelie", "Jean-Pierre Jeunet", 2001, "Romance", 4.7, 8);
        
        when(movieService.getMovieById(1L)).thenReturn(movie);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Amelie"));
    }
    
    @Test
    void getAverageRating_shouldReturnAverageRating() throws Exception {
        // Arrange
        when(movieService.getAverageRating(1L)).thenReturn(4.5);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/1/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("4.5"));
    }
}