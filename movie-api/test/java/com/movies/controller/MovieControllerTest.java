package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.dto.MovieDTO;
import com.movies.service.MovieService;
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

@WebMvcTest(MovieController.class)
class MovieControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private MovieService movieService;
    
    @Test
    void getAllMovies_ShouldReturnMoviesList() throws Exception {
        // Arrange
        MovieDTO movie1 = MovieDTO.builder()
                .id(1L)
                .title("Inception")
                .director("Christopher Nolan")
                .releaseYear(2010)
                .build();
        
        MovieDTO movie2 = MovieDTO.builder()
                .id(2L)
                .title("The Dark Knight")
                .director("Christopher Nolan")
                .releaseYear(2008)
                .build();
        
        List<MovieDTO> movies = Arrays.asList(movie1, movie2);
        when(movieService.getAllMovies()).thenReturn(movies);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].title").value("Inception"))
                .andExpect(jsonPath("$.data[0].director").value("Christopher Nolan"))
                .andExpect(jsonPath("$.data[0].releaseYear").value(2010))
                .andExpect(jsonPath("$.data[1].title").value("The Dark Knight"))
                .andExpect(jsonPath("$.data[1].releaseYear").value(2008));
        
        verify(movieService, times(1)).getAllMovies();
    }
    
    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() throws Exception {
        // Arrange
        Long movieId = 1L;
        MovieDTO movie = MovieDTO.builder()
                .id(movieId)
                .title("Inception")
                .director("Christopher Nolan")
                .releaseYear(2010)
                .description("A mind-bending thriller")
                .build();
        
        when(movieService.getMovieById(movieId)).thenReturn(movie);
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}", movieId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(movieId))
                .andExpect(jsonPath("$.data.title").value("Inception"))
                .andExpect(jsonPath("$.data.director").value("Christopher Nolan"))
                .andExpect(jsonPath("$.data.releaseYear").value(2010))
                .andExpect(jsonPath("$.data.description").value("A mind-bending thriller"));
        
        verify(movieService, times(1)).getMovieById(movieId);
    }
    
    @Test
    void getMovieById_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Arrange
        Long invalidId = 999L;
        when(movieService.getMovieById(invalidId))
            .thenThrow(new com.movies.exception.MovieNotFoundException("Movie not found"));
        
        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}", invalidId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Movie not found"));
        
        verify(movieService, times(1)).getMovieById(invalidId);
    }
    
    @Test
    void createMovie_WithValidData_ShouldReturnCreatedMovie() throws Exception {
        // Arrange
        MovieDTO requestMovie = MovieDTO.builder()
                .title("New Movie")
                .director("New Director")
                .releaseYear(2023)
                .description("New Description")
                .build();
        
        MovieDTO responseMovie = MovieDTO.builder()
                .id(1L)
                .title("New Movie")
                .director("New Director")
                .releaseYear(2023)
                .description("New Description")
                .build();
        
        when(movieService.createMovie(any(MovieDTO.class))).thenReturn(responseMovie);
        
        // Act & Assert
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestMovie)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Movie created successfully"))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.title").value("New Movie"))
                .andExpect(jsonPath("$.data.director").value("New Director"))
                .andExpect(jsonPath("$.data.releaseYear").value(2023));
        
        verify(movieService, times(1)).createMovie(any(MovieDTO.class));
    }
    
    @Test
    void createMovie_WithEmptyData_ShouldReturnBadRequest() throws Exception {
        // Arrange - Empty movie data
        MovieDTO emptyMovie = MovieDTO.builder().build();
        
        // Act & Assert
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emptyMovie)))
                .andExpect(status().isBadRequest());
        
        verify(movieService, never()).createMovie(any(MovieDTO.class));
    }
    
    @Test
    void updateMovie_WithValidData_ShouldReturnUpdatedMovie() throws Exception {
        // Arrange
        Long movieId = 1L;
        MovieDTO requestMovie = MovieDTO.builder()
                .title("Updated Title")
                .director("Updated Director")
                .releaseYear(2023)
                .description("Updated Description")
                .build();
        
        MovieDTO responseMovie = MovieDTO.builder()
                .id(movieId)
                .title("Updated Title")
                .director("Updated Director")
                .releaseYear(2023)
                .description("Updated Description")
                .build();
        
        when(movieService.updateMovie(eq(movieId), any(MovieDTO.class))).thenReturn(responseMovie);
        
        // Act & Assert
        mockMvc.perform(put("/api/movies/{id}", movieId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestMovie)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Movie updated successfully"))
                .andExpect(jsonPath("$.data.id").value(movieId))
                .andExpect(jsonPath("$.data.title").value("Updated Title"))
                .andExpect(jsonPath("$.data.director").value("Updated Director"));
        
        verify(movieService, times(1)).updateMovie(eq(movieId), any(MovieDTO.class));
    }
    
    @Test
    void updateMovie_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Arrange
        Long invalidId = 999L;
        MovieDTO requestMovie = MovieDTO.builder()
                .title("Updated Title")
                .director("Updated Director")
                .build();
        
        when(movieService.updateMovie(eq(invalidId), any(MovieDTO.class)))
            .thenThrow(new com.movies.exception.MovieNotFoundException("Movie not found"));
        
        // Act & Assert
        mockMvc.perform(put("/api/movies/{id}", invalidId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestMovie)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
        
        verify(movieService, times(1)).updateMovie(eq(invalidId), any(MovieDTO.class));
    }
    
    @Test
    void deleteMovie_WithValidId_ShouldReturnNoContent() throws Exception {
        // Arrange
        Long movieId = 1L;
        doNothing().when(movieService).deleteMovie(movieId);
        
        // Act & Assert
        mockMvc.perform(delete("/api/movies/{id}", movieId))
                .andExpect(status().isNoContent());
        
        verify(movieService, times(1)).deleteMovie(movieId);
    }
    
    @Test
    void deleteMovie_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Arrange
        Long invalidId = 999L;
        doThrow(new com.movies.exception.MovieNotFoundException("Movie not found"))
            .when(movieService).deleteMovie(invalidId);
        
        // Act & Assert
        mockMvc.perform(delete("/api/movies/{id}", invalidId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Movie not found"));
        
        verify(movieService, times(1)).deleteMovie(invalidId);
    }
    
    @Test
    void createMovie_WithNullFields_ShouldReturnBadRequest() throws Exception {
        // Arrange - Movie with null required fields
        MovieDTO invalidMovie = MovieDTO.builder()
                .title("") // Empty title
                .director(null) // Null director
                .releaseYear(null) // Null release year
                .build();
        
        // Act & Assert
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidMovie)))
                .andExpect(status().isBadRequest());
        
        verify(movieService, never()).createMovie(any(MovieDTO.class));
    }
    
    @Test
    void updateMovie_WithEmptyBody_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Long movieId = 1L;
        MovieDTO emptyMovie = MovieDTO.builder().build();
        
        // Act & Assert
        mockMvc.perform(put("/api/movies/{id}", movieId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emptyMovie)))
                .andExpect(status().isBadRequest());
        
        verify(movieService, never()).updateMovie(eq(movieId), any(MovieDTO.class));
    }
    
    @Test
    void getAllMovies_WhenNoMoviesExist_ShouldReturnEmptyList() throws Exception {
        // Arrange
        when(movieService.getAllMovies()).thenReturn(List.of());
        
        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(0));
        
        verify(movieService, times(1)).getAllMovies();
    }
}