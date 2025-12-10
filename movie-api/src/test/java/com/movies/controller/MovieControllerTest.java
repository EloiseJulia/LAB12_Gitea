package com.movies.controller;

import com.movies.entity.Movie;
import com.movies.exception.ResourceNotFoundException;
import com.movies.service.MovieService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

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
        testMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovie.setId(1L);
    }
    
    @Test
    void getAllMovies_shouldReturnMoviesList() throws Exception {
        // Arrange
        Movie movie2 = new Movie("The Matrix", "Wachowski", 1999, "Sci-Fi");
        movie2.setId(2L);
        List<Movie> movies = Arrays.asList(testMovie, movie2);
        when(movieService.getAllMovies()).thenReturn(movies);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Inception")))
                .andExpect(jsonPath("$[1].title", is("The Matrix")));
        
        verify(movieService, times(1)).getAllMovies();
    }
    
    @Test
    void getMovieById_whenMovieExists_shouldReturnMovie() throws Exception {
        // Arrange
        when(movieService.getMovieById(1L)).thenReturn(testMovie);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.title", is("Inception")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")))
                .andExpect(jsonPath("$.releaseYear", is(2010)))
                .andExpect(jsonPath("$.genre", is("Sci-Fi")));
        
        verify(movieService, times(1)).getMovieById(1L);
    }
    
    @Test
    void getMovieById_whenMovieDoesNotExist_shouldReturn404() throws Exception {
        // Arrange
        when(movieService.getMovieById(999L))
            .thenThrow(new ResourceNotFoundException("Movie not found with id: 999"));
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Movie not found")));
        
        verify(movieService, times(1)).getMovieById(999L);
    }
    
    @Test
    void createMovie_withValidData_shouldReturnCreatedMovie() throws Exception {
        // Arrange
        Movie newMovie = new Movie("Interstellar", "Christopher Nolan", 2014, "Sci-Fi");
        newMovie.setId(2L);
        when(movieService.createMovie(any(Movie.class))).thenReturn(newMovie);
        
        // Act & Assert
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newMovie)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(2)))
                .andExpect(jsonPath("$.title", is("Interstellar")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")))
                .andExpect(jsonPath("$.releaseYear", is(2014)));
        
        verify(movieService, times(1)).createMovie(any(Movie.class));
    }
    
    @Test
    void updateMovie_whenMovieExists_shouldReturnUpdatedMovie() throws Exception {
        // Arrange
        Movie updatedMovie = new Movie("Inception Updated", "Nolan", 2010, "Thriller");
        updatedMovie.setId(1L);
        when(movieService.updateMovie(eq(1L), any(Movie.class))).thenReturn(updatedMovie);
        
        // Act & Assert
        mockMvc.perform(put("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedMovie)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Inception Updated")))
                .andExpect(jsonPath("$.genre", is("Thriller")));
        
        verify(movieService, times(1)).updateMovie(eq(1L), any(Movie.class));
    }
    
    @Test
    void deleteMovie_whenMovieExists_shouldReturn204() throws Exception {
        // Arrange
        doNothing().when(movieService).deleteMovie(1L);
        
        // Act & Assert
        mockMvc.perform(delete("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
        
        verify(movieService, times(1)).deleteMovie(1L);
    }
    
    @Test
    void searchMovies_shouldReturnMatchingMovies() throws Exception {
        // Arrange
        List<Movie> movies = Arrays.asList(testMovie);
        when(movieService.searchMoviesByTitle("Inception")).thenReturn(movies);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/search")
                .param("title", "Inception")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Inception")));
        
        verify(movieService, times(1)).searchMoviesByTitle("Inception");
    }
}
