package com.movies.controller;

import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.model.Movie;
import com.movies.service.MovieService;

@WebMvcTest(MovieController.class)
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MovieService movieService;

    @Test
    void testGetAllMovies_ReturnsOk() throws Exception {
        // Arrange
        Movie movie1 = new Movie("Inception", "Christopher Nolan", 2010, "Description");
        movie1.setId(1L);
        Movie movie2 = new Movie("Interstellar", "Christopher Nolan", 2014, "Description");
        movie2.setId(2L);
        
        when(movieService.getAllMovies()).thenReturn(Arrays.asList(movie1, movie2));

        // Act & Assert
        mockMvc.perform(get("/api/movies"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].title").value("Inception"))
            .andExpect(jsonPath("$[1].title").value("Interstellar"))
            .andExpect(jsonPath("$[0].director").value("Christopher Nolan"))
            .andExpect(jsonPath("$[1].director").value("Christopher Nolan"));
        
        verify(movieService, times(1)).getAllMovies();
    }

    @Test
    void testGetMovieById_Found_ReturnsOk() throws Exception {
        // Arrange
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Description");
        movie.setId(1L);
        when(movieService.getMovieById(1L)).thenReturn(Optional.of(movie));

        // Act & Assert
        mockMvc.perform(get("/api/movies/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Inception"))
            .andExpect(jsonPath("$.director").value("Christopher Nolan"))
            .andExpect(jsonPath("$.releaseYear").value(2010));
        
        verify(movieService, times(1)).getMovieById(1L);
    }

    @Test
    void testGetMovieById_NotFound_ReturnsNotFound() throws Exception {
        // Arrange
        when(movieService.getMovieById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/movies/99"))
            .andExpect(status().isNotFound());
        
        verify(movieService, times(1)).getMovieById(99L);
    }

    @Test
    void testCreateMovie_ValidInput_ReturnsCreated() throws Exception {
        // Arrange
        Movie newMovie = new Movie("The Matrix", "The Wachowskis", 1999, "Description");
        newMovie.setId(1L);
        when(movieService.createMovie(any(Movie.class))).thenReturn(newMovie);

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newMovie)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("The Matrix"))
            .andExpect(jsonPath("$.director").value("The Wachowskis"));
        
        verify(movieService, times(1)).createMovie(any(Movie.class));
    }

    @Test
    void testCreateMovie_InvalidInput_ReturnsBadRequest() throws Exception {
        // Arrange
        Movie invalidMovie = new Movie("", "", null, "");

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidMovie)))
            .andExpect(status().isBadRequest());
        
        verify(movieService, never()).createMovie(any());
    }

    @Test
    void testUpdateMovie_Success_ReturnsOk() throws Exception {
        // Arrange
        Movie updatedMovie = new Movie("Inception Updated", "Director Updated", 2011, "Updated");
        updatedMovie.setId(1L);
        when(movieService.updateMovie(eq(1L), any(Movie.class))).thenReturn(updatedMovie);

        // Act & Assert
        mockMvc.perform(put("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedMovie)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Inception Updated"));
        
        verify(movieService, times(1)).updateMovie(eq(1L), any(Movie.class));
    }

    @Test
    void testUpdateMovie_NotFound_ReturnsNotFound() throws Exception {
        // Arrange
        Movie updatedMovie = new Movie("Updated", "Director", 2024, "Description");
        when(movieService.updateMovie(eq(99L), any(Movie.class)))
            .thenThrow(new RuntimeException("Movie not found"));

        // Act & Assert
        mockMvc.perform(put("/api/movies/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedMovie)))
            .andExpect(status().isNotFound());
        
        verify(movieService, times(1)).updateMovie(eq(99L), any(Movie.class));
    }

    @Test
    void testDeleteMovie_Success_ReturnsNoContent() throws Exception {
        // Arrange
        doNothing().when(movieService).deleteMovie(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/movies/1"))
            .andExpect(status().isNoContent());
        
        verify(movieService, times(1)).deleteMovie(1L);
    }

    @Test
    void testDeleteMovie_NotFound_ReturnsNotFound() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Movie not found")).when(movieService).deleteMovie(99L);

        // Act & Assert
        mockMvc.perform(delete("/api/movies/99"))
            .andExpect(status().isNotFound());
        
        verify(movieService, times(1)).deleteMovie(99L);
    }

    @Test
    void testSearchMoviesByTitle_ReturnsOk() throws Exception {
        // Arrange
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Description");
        when(movieService.searchMoviesByTitle("Inception")).thenReturn(Arrays.asList(movie));

        // Act & Assert
        mockMvc.perform(get("/api/movies/search/title")
                .param("title", "Inception"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].title").value("Inception"));
        
        verify(movieService, times(1)).searchMoviesByTitle("Inception");
    }

    @Test
    void testSearchMoviesByDirector_ReturnsOk() throws Exception {
        // Arrange
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Description");
        when(movieService.searchMoviesByDirector("Nolan")).thenReturn(Arrays.asList(movie));

        // Act & Assert
        mockMvc.perform(get("/api/movies/search/director")
                .param("director", "Nolan"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].director").value("Christopher Nolan"));
        
        verify(movieService, times(1)).searchMoviesByDirector("Nolan");
    }

    @Test
    void testSearchMoviesByKeyword_ReturnsOk() throws Exception {
        // Arrange
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Description");
        when(movieService.searchMoviesByKeyword("Inception")).thenReturn(Arrays.asList(movie));

        // Act & Assert
        mockMvc.perform(get("/api/movies/search/keyword")
                .param("keyword", "Inception"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].title").value("Inception"));
        
        verify(movieService, times(1)).searchMoviesByKeyword("Inception");
    }

    @Test
    void testGetMoviesByYearRange_Success_ReturnsOk() throws Exception {
        // Arrange
        Movie movie = new Movie("Inception", "Christopher Nolan", 2010, "Description");
        when(movieService.getMoviesByYearRange(2000, 2020)).thenReturn(Arrays.asList(movie));

        // Act & Assert
        mockMvc.perform(get("/api/movies/year-range")
                .param("startYear", "2000")
                .param("endYear", "2020"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].releaseYear").value(2010));
        
        verify(movieService, times(1)).getMoviesByYearRange(2000, 2020);
    }

    @Test
    void testGetMoviesByYearRange_InvalidRange_ReturnsBadRequest() throws Exception {
        // Arrange
        when(movieService.getMoviesByYearRange(2020, 2000))
            .thenThrow(new IllegalArgumentException("Invalid range"));

        // Act & Assert
        mockMvc.perform(get("/api/movies/year-range")
                .param("startYear", "2020")
                .param("endYear", "2000"))
            .andExpect(status().isBadRequest());
        
        verify(movieService, times(1)).getMoviesByYearRange(2020, 2000);
    }

    @Test
    void testCreateMovie_YearBoundary_1887_ReturnsBadRequest() throws Exception {
        // Arrange
        Movie invalidMovie = new Movie("Title", "Director", 1887, "Description");

        // Act & Assert
        // Validation happens at Controller level via @Valid, service is never called
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidMovie)))
            .andExpect(status().isBadRequest());
        
        verify(movieService, never()).createMovie(any(Movie.class));
    }

    @Test
    void testCreateMovie_YearBoundary_2101_ReturnsBadRequest() throws Exception {
        // Arrange
        Movie invalidMovie = new Movie("Title", "Director", 2101, "Description");

        // Act & Assert
        // Validation happens at Controller level via @Valid, service is never called
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidMovie)))
            .andExpect(status().isBadRequest());
        
        verify(movieService, never()).createMovie(any(Movie.class));
    }

    @Test
    void testCreateMovie_NullDirector_ReturnsBadRequest() throws Exception {
        // Arrange
        Movie invalidMovie = new Movie("Title", null, 2023, "Description");

        // Act & Assert
        // Validation happens at Controller level via @Valid, service is never called
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidMovie)))
            .andExpect(status().isBadRequest());
        
        verify(movieService, never()).createMovie(any(Movie.class));
    }

    @Test
    void testCreateMovie_EmptyTitle_ReturnsBadRequest() throws Exception {
        // Arrange
        Movie invalidMovie = new Movie("", "Director", 2023, "Description");

        // Act & Assert
        // Validation happens at Controller level via @Valid, service is never called
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidMovie)))
            .andExpect(status().isBadRequest());
        
        verify(movieService, never()).createMovie(any(Movie.class));
    }

    @Test
    void testUpdateMovie_InvalidYear_ReturnsBadRequest() throws Exception {
        // Arrange
        Movie invalidMovie = new Movie("Title", "Director", 1887, "Description");

        // Act & Assert
        // Validation happens at Controller level via @Valid, service is never called
        mockMvc.perform(put("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidMovie)))
            .andExpect(status().isBadRequest());
        
        verify(movieService, never()).updateMovie(eq(1L), any(Movie.class));
    }
}
