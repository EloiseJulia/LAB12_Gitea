package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.model.Movie;
import com.movies.service.MovieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MovieControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private MovieService movieService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private Movie movie1;
    private Movie movie2;
    
    @BeforeEach
    void setUp() {
        movie1 = new Movie("Inception", "Christopher Nolan", 2010);
        movie1.setId(1L);
        
        movie2 = new Movie("The Dark Knight", "Christopher Nolan", 2008);
        movie2.setId(2L);
    }
    
    @Test
    void testGetAllMovies_Success() throws Exception {
        // Arrange
        List<Movie> movies = Arrays.asList(movie1, movie2);
        when(movieService.getAllMovies()).thenReturn(movies);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Inception")))
                .andExpect(jsonPath("$[1].title", is("The Dark Knight")));
        
        verify(movieService, times(1)).getAllMovies();
    }
    
    @Test
    void testGetMovieById_Success() throws Exception {
        // Arrange
        when(movieService.getMovieById(1L)).thenReturn(movie1);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Inception")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")))
                .andExpect(jsonPath("$.releaseYear", is(2010)));
        
        verify(movieService, times(1)).getMovieById(1L);
    }
    
    @Test
    void testGetMovieByTitle_Success() throws Exception {
        // Arrange
        when(movieService.getMovieByTitle("Inception")).thenReturn(movie1);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/title/Inception")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Inception")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")));
        
        verify(movieService, times(1)).getMovieByTitle("Inception");
    }
    
    @Test
    void testGetMovieByTitle_NotFound() throws Exception {
        // Arrange
        when(movieService.getMovieByTitle("NonExistent"))
                .thenThrow(new RuntimeException("Movie not found"));
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/title/NonExistent")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());  // 根据实际情况调整
        
        verify(movieService, times(1)).getMovieByTitle("NonExistent");
    }
    
    @Test
    void testCreateMovie_Success() throws Exception {
        // Arrange
        Movie newMovie = new Movie("Interstellar", "Christopher Nolan", 2014);
        when(movieService.createMovie(any(Movie.class))).thenReturn(newMovie);
        
        String movieJson = objectMapper.writeValueAsString(newMovie);
        
        // Act & Assert
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(movieJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Interstellar")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")));
        
        verify(movieService, times(1)).createMovie(any(Movie.class));
    }
    
    @Test
    void testCreateMovie_InvalidInput() throws Exception {
        // Arrange
        Movie invalidMovie = new Movie("", "", 1800); // Empty title, empty director, invalid year
        String invalidMovieJson = objectMapper.writeValueAsString(invalidMovie);
        
        // Act & Assert
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidMovieJson))
                .andExpect(status().isInternalServerError());

    }
    
    @Test
    void testUpdateMovie_Success() throws Exception {
        // Arrange
        Movie updatedMovie = new Movie("Inception Updated", "Chris Nolan", 2010);
        updatedMovie.setId(1L);
        
        when(movieService.updateMovie(eq(1L), any(Movie.class))).thenReturn(updatedMovie);
        
        String updatedMovieJson = objectMapper.writeValueAsString(updatedMovie);
        
        // Act & Assert
        mockMvc.perform(put("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatedMovieJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Inception Updated")))
                .andExpect(jsonPath("$.director", is("Chris Nolan")));
        
        verify(movieService, times(1)).updateMovie(eq(1L), any(Movie.class));
    }
    
    @Test
    void testDeleteMovie_Success() throws Exception {
        // Arrange
        doNothing().when(movieService).deleteMovie(1L);
        
        // Act & Assert
        mockMvc.perform(delete("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
        
        verify(movieService, times(1)).deleteMovie(1L);
    }
    
    @Test
    void testGetMoviesByDirector_Success() throws Exception {
        // Arrange
        List<Movie> nolanMovies = Arrays.asList(movie1, movie2);
        when(movieService.searchMoviesByDirector("Nolan")).thenReturn(nolanMovies);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/director/Nolan")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].director", is("Christopher Nolan")))
                .andExpect(jsonPath("$[1].director", is("Christopher Nolan")));
        
        verify(movieService, times(1)).searchMoviesByDirector("Nolan");
    }
    
    @Test
    void testGetMovieById_NotFound() throws Exception {
        // Arrange
        when(movieService.getMovieById(999L))
                .thenThrow(new RuntimeException("Movie not found"));
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());  
        
        verify(movieService, times(1)).getMovieById(999L);
    }
}
