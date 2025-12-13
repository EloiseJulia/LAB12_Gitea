package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.entity.Movie;
import com.movies.service.MovieService;
import com.movies.service.RatingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;
    
    @MockBean
    private RatingService ratingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllMovies_ShouldReturnMoviesList() throws Exception {
        // Arrange
        Movie movie1 = new Movie();
        movie1.setId(1L);
        movie1.setTitle("Inception");
        
        Movie movie2 = new Movie();
        movie2.setId(2L);
        movie2.setTitle("The Godfather");
        
        List<Movie> movies = Arrays.asList(movie1, movie2);
        when(movieService.getAllMovies()).thenReturn(movies);

        // Act & Assert
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Inception"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("The Godfather"));
        
        verify(movieService, times(1)).getAllMovies();
    }

    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() throws Exception {
        // Arrange
        Movie movie = new Movie();
        movie.setId(1L);
        movie.setTitle("Inception");
        movie.setDirector("Christopher Nolan");
        movie.setReleaseYear(2010);
        movie.setGenre("Sci-Fi");
        
        when(movieService.getMovieById(1L)).thenReturn(movie);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.director").value("Christopher Nolan"))
                .andExpect(jsonPath("$.releaseYear").value(2010))
                .andExpect(jsonPath("$.genre").value("Sci-Fi"));
        
        verify(movieService, times(1)).getMovieById(1L);
    }

    @Test
    void getMovieById_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(movieService.getMovieById(999L))
            .thenThrow(new com.movies.exception.MovieNotFoundException("Movie not found with id: 999"));

        // Act & Assert
        mockMvc.perform(get("/api/movies/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
        
        verify(movieService, times(1)).getMovieById(999L);
    }

    @Test
    void getAverageRating_ShouldReturnAverage() throws Exception {
        // Arrange
        when(movieService.calculateAverageRating(1L)).thenReturn(4.5);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1/average-rating")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movieId").value(1))
                .andExpect(jsonPath("$.averageRating").value(4.5));
        
        verify(movieService, times(1)).calculateAverageRating(1L);
    }

    @Test
    void createMovie_WithValidData_ShouldReturnCreated() throws Exception {
        // Arrange
        Movie movie = new Movie();
        movie.setTitle("New Movie");
        movie.setDirector("New Director");
        movie.setReleaseYear(2023);
        movie.setGenre("Action");
        
        Movie savedMovie = new Movie();
        savedMovie.setId(1L);
        savedMovie.setTitle("New Movie");
        savedMovie.setDirector("New Director");
        savedMovie.setReleaseYear(2023);
        savedMovie.setGenre("Action");
        
        when(movieService.createMovie(any(Movie.class))).thenReturn(savedMovie);

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("New Movie"));
        
        verify(movieService, times(1)).createMovie(any(Movie.class));
    }
}
