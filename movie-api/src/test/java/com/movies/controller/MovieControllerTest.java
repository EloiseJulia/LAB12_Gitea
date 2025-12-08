package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.movies.dto.MovieDTO;
import com.movies.exception.ResourceNotFoundException;
import com.movies.security.JwtService;
import com.movies.service.MovieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("MovieController Integration Tests")
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @MockBean
    private JwtService jwtService;

    private ObjectMapper objectMapper;
    private MovieDTO testMovieDTO;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        testMovieDTO = MovieDTO.builder()
                .id(1L)
                .title("Inception")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .description("A mind-bending thriller")
                .averageRating(9.0)
                .ratingCount(100)
                .build();
    }

    @Test
    @DisplayName("GET /api/movies - Should return all movies")
    void getAllMovies_ShouldReturnMovieList() throws Exception {
        // Arrange
        MovieDTO movie2 = MovieDTO.builder()
                .id(2L)
                .title("The Dark Knight")
                .director("Christopher Nolan")
                .genre("Action")
                .releaseDate(LocalDate.of(2008, 7, 18))
                .averageRating(9.5)
                .ratingCount(200)
                .build();

        when(movieService.getAllMovies()).thenReturn(Arrays.asList(testMovieDTO, movie2));

        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Inception"))
                .andExpect(jsonPath("$[1].title").value("The Dark Knight"));
    }

    @Test
    @DisplayName("GET /api/movies/{id} - Should return movie when exists")
    void getMovieById_WhenMovieExists_ShouldReturnMovie() throws Exception {
        // Arrange
        when(movieService.getMovieById(1L)).thenReturn(testMovieDTO);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.director").value("Christopher Nolan"))
                .andExpect(jsonPath("$.genre").value("Sci-Fi"))
                .andExpect(jsonPath("$.averageRating").value(9.0));
    }

    @Test
    @DisplayName("GET /api/movies/{id} - Should return 404 when movie not found")
    void getMovieById_WhenMovieNotFound_ShouldReturn404() throws Exception {
        // Arrange
        when(movieService.getMovieById(999L))
                .thenThrow(new ResourceNotFoundException("Movie", 999L));

        // Act & Assert
        mockMvc.perform(get("/api/movies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("POST /api/movies - Should create movie when authenticated")
    void createMovie_WhenAuthenticated_ShouldCreateMovie() throws Exception {
        // Arrange
        MovieDTO inputDTO = MovieDTO.builder()
                .title("Inception")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .description("A mind-bending thriller")
                .build();

        when(movieService.createMovie(any(MovieDTO.class))).thenReturn(testMovieDTO);

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Inception"));
    }

    @Test
    @DisplayName("POST /api/movies - Should return 401 when not authenticated")
    void createMovie_WhenNotAuthenticated_ShouldReturn401() throws Exception {
        // Arrange
        MovieDTO inputDTO = MovieDTO.builder()
                .title("Inception")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("PUT /api/movies/{id} - Should update movie when authenticated")
    void updateMovie_WhenAuthenticated_ShouldUpdateMovie() throws Exception {
        // Arrange
        MovieDTO updateDTO = MovieDTO.builder()
                .title("Inception Updated")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .description("Updated description")
                .build();

        MovieDTO updatedMovie = MovieDTO.builder()
                .id(1L)
                .title("Inception Updated")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .description("Updated description")
                .averageRating(9.0)
                .ratingCount(100)
                .build();

        when(movieService.updateMovie(eq(1L), any(MovieDTO.class))).thenReturn(updatedMovie);

        // Act & Assert
        mockMvc.perform(put("/api/movies/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Inception Updated"));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    @DisplayName("DELETE /api/movies/{id} - Should delete movie when authenticated")
    void deleteMovie_WhenAuthenticated_ShouldReturn204() throws Exception {
        // Act & Assert
        mockMvc.perform(delete("/api/movies/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/movies/search - Should return matching movies")
    void searchMovies_ShouldReturnMatchingMovies() throws Exception {
        // Arrange
        when(movieService.searchMoviesByTitle("Inception"))
                .thenReturn(Collections.singletonList(testMovieDTO));

        // Act & Assert
        mockMvc.perform(get("/api/movies/search")
                        .param("title", "Inception"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Inception"));
    }

    @Test
    @DisplayName("POST /api/movies - Should return 400 for invalid data")
    @WithMockUser(username = "testuser", roles = {"USER"})
    void createMovie_WithInvalidData_ShouldReturn400() throws Exception {
        // Arrange - missing required fields
        MovieDTO invalidDTO = MovieDTO.builder()
                .title("")  // Empty title
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());
    }
}

