package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.model.Movie;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
        testMovie.setDuration(136);
    }

    @Test
    void testGetAllMovies_ShouldReturnListOfMovies() throws Exception {
        // Arrange
        List<Movie> movies = Arrays.asList(testMovie);
        when(movieService.getAllMovies()).thenReturn(movies);

        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].title").value("The Matrix"))
                .andExpect(jsonPath("$[0].director").value("Wachowski Brothers"));

        verify(movieService, times(1)).getAllMovies();
    }

    @Test
    void testGetMovieById_WhenMovieExists_ShouldReturnMovie() throws Exception {
        // Arrange
        when(movieService.getMovieById(1L)).thenReturn(testMovie);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("The Matrix"))
                .andExpect(jsonPath("$.duration").value(136));

        verify(movieService, times(1)).getMovieById(1L);
    }

    @Test
    void testCreateMovie_WithValidData_ShouldReturnCreatedMovie() throws Exception {
        // Arrange
        Movie newMovie = new Movie();
        newMovie.setTitle("Inception");
        newMovie.setDirector("Christopher Nolan");
        newMovie.setReleaseDate(LocalDate.of(2010, 7, 16));
        newMovie.setDuration(148);

        when(movieService.createMovie(any(Movie.class))).thenReturn(newMovie);

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newMovie)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Inception"));

        verify(movieService, times(1)).createMovie(any(Movie.class));
    }

    @Test
    void testCreateMovie_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Movie invalidMovie = new Movie();
        invalidMovie.setTitle(""); // Empty title should fail validation

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidMovie)))
                .andExpect(status().isBadRequest());

        verify(movieService, never()).createMovie(any());
    }

    @Test
    void testUpdateMovie_WithValidData_ShouldReturnUpdatedMovie() throws Exception {
        // Arrange
        Movie updatedMovie = new Movie();
        updatedMovie.setTitle("The Matrix Reloaded");
        updatedMovie.setDuration(138);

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
    void testDeleteMovie_ShouldReturnNoContent() throws Exception {
        // Arrange
        doNothing().when(movieService).deleteMovie(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/movies/1"))
                .andExpect(status().isNoContent());

        verify(movieService, times(1)).deleteMovie(1L);
    }

    @Test
    void testSearchMoviesByTitle_ShouldReturnMatchingMovies() throws Exception {
        // Arrange
        List<Movie> movies = Arrays.asList(testMovie);
        when(movieService.searchMoviesByTitle("matrix")).thenReturn(movies);

        // Act & Assert
        mockMvc.perform(get("/api/movies/search/title")
                        .param("title", "matrix"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("The Matrix"));

        verify(movieService, times(1)).searchMoviesByTitle("matrix");
    }
}

