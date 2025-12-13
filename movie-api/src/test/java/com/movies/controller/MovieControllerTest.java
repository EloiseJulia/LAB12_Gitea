package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.entity.Movie;
import com.movies.service.MovieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import static org.mockito.ArgumentMatchers.any;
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
    
    private Movie testMovie;
    
    @BeforeEach
    void setUp() {
        testMovie = new Movie();
        testMovie.setId(1L);
        testMovie.setTitle("The Matrix");
        testMovie.setDirector("Wachowski Brothers");
        testMovie.setReleaseDate(LocalDate.of(1999, 3, 31));
        testMovie.setDescription("A computer hacker learns about the true nature of reality");
    }
    
    @Test
    void testGetAllMovies_ShouldReturn200AndListOfMovies() throws Exception {
        // Arrange
        List<Movie> movies = Arrays.asList(testMovie);
        when(movieService.getAllMovies()).thenReturn(movies);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("The Matrix"))
                .andExpect(jsonPath("$[0].director").value("Wachowski Brothers"));
        
        verify(movieService, times(1)).getAllMovies();
    }
    
    @Test
    void testGetMovieById_WhenMovieExists_ShouldReturn200AndMovie() throws Exception {
        // Arrange
        when(movieService.getMovieById(1L)).thenReturn(Optional.of(testMovie));
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("The Matrix"));
        
        verify(movieService, times(1)).getMovieById(1L);
    }
    
    @Test
    void testGetMovieById_WhenMovieNotExists_ShouldReturn404() throws Exception {
        // Arrange
        when(movieService.getMovieById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/999"))
                .andExpect(status().isNotFound());
        
        verify(movieService, times(1)).getMovieById(999L);
    }
    
    @Test
    void testCreateMovie_WithValidData_ShouldReturn201AndCreatedMovie() throws Exception {
        // Arrange
        Movie newMovie = new Movie("Inception", "Christopher Nolan", 
                LocalDate.of(2010, 7, 16), "A mind-bending thriller");
        newMovie.setId(2L);
        
        when(movieService.createMovie(any(Movie.class))).thenReturn(newMovie);
        
        // Act & Assert
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newMovie)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Inception"));
        
        verify(movieService, times(1)).createMovie(any(Movie.class));
    }
    
    @Test
    void testCreateMovie_WithInvalidData_ShouldReturn400() throws Exception {
        // Arrange
        Movie invalidMovie = new Movie();
        invalidMovie.setTitle(""); // Empty title
        
        when(movieService.createMovie(any(Movie.class)))
                .thenThrow(new IllegalArgumentException("Movie title cannot be empty"));
        
        // Act & Assert
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidMovie)))
                .andExpect(status().isBadRequest());
        
        verify(movieService, times(1)).createMovie(any(Movie.class));
    }
    
    @Test
    void testUpdateMovie_WhenMovieExists_ShouldReturn200AndUpdatedMovie() throws Exception {
        // Arrange
        Movie updatedMovie = new Movie();
        updatedMovie.setId(1L);
        updatedMovie.setTitle("The Matrix Reloaded");
        
        when(movieService.updateMovie(eq(1L), any(Movie.class))).thenReturn(updatedMovie);
        
        // Act & Assert
        mockMvc.perform(put("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedMovie)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("The Matrix Reloaded"));
        
        verify(movieService, times(1)).updateMovie(eq(1L), any(Movie.class));
    }
    
    @Test
    void testUpdateMovie_WhenMovieNotExists_ShouldReturn404() throws Exception {
        // Arrange
        Movie updatedMovie = new Movie();
        updatedMovie.setTitle("New Title");
        
        when(movieService.updateMovie(eq(999L), any(Movie.class)))
                .thenThrow(new IllegalArgumentException("Movie not found"));
        
        // Act & Assert
        mockMvc.perform(put("/api/movies/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedMovie)))
                .andExpect(status().isNotFound());
        
        verify(movieService, times(1)).updateMovie(eq(999L), any(Movie.class));
    }
    
    @Test
    void testDeleteMovie_WhenMovieExists_ShouldReturn204() throws Exception {
        // Arrange
        doNothing().when(movieService).deleteMovie(1L);
        
        // Act & Assert
        mockMvc.perform(delete("/api/movies/1"))
                .andExpect(status().isNoContent());
        
        verify(movieService, times(1)).deleteMovie(1L);
    }
    
    @Test
    void testDeleteMovie_WhenMovieNotExists_ShouldReturn404() throws Exception {
        // Arrange
        doThrow(new IllegalArgumentException("Movie not found"))
                .when(movieService).deleteMovie(999L);
        
        // Act & Assert
        mockMvc.perform(delete("/api/movies/999"))
                .andExpect(status().isNotFound());
        
        verify(movieService, times(1)).deleteMovie(999L);
    }
}

