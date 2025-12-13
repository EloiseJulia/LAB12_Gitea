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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@WebMvcTest(MovieController.class)
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MovieService movieService;

    private MovieResponse movie1;
    private MovieResponse movie2;

    @BeforeEach
    void setUp() {
        movie1 = new MovieResponse(
            1L, "Inception", "Christopher Nolan", 
            2010, "Sci-Fi", 4.5, 10
        );
        
        movie2 = new MovieResponse(
            2L, "The Shawshank Redemption", "Frank Darabont", 
            1994, "Drama", 4.8, 15
        );
    }

    @Test
    void getAllMovies_ShouldReturnMoviesList() throws Exception {
        // Arrange
        List<MovieResponse> movies = Arrays.asList(movie1, movie2);
        when(movieService.getAllMovies()).thenReturn(movies);

        // Act & Assert
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].title", is("Inception")))
                .andExpect(jsonPath("$[0].director", is("Christopher Nolan")))
                .andExpect(jsonPath("$[0].releaseYear", is(2010)))
                .andExpect(jsonPath("$[0].genre", is("Sci-Fi")))
                .andExpect(jsonPath("$[0].averageRating", is(4.5)))
                .andExpect(jsonPath("$[0].totalRatings", is(10)))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].title", is("The Shawshank Redemption")));
        
        verify(movieService, times(1)).getAllMovies();
    }

    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() throws Exception {
        // Arrange
        when(movieService.getMovieById(1L)).thenReturn(movie1);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.title", is("Inception")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")))
                .andExpect(jsonPath("$.releaseYear", is(2010)))
                .andExpect(jsonPath("$.genre", is("Sci-Fi")))
                .andExpect(jsonPath("$.averageRating", is(4.5)))
                .andExpect(jsonPath("$.totalRatings", is(10)));
        
        verify(movieService, times(1)).getMovieById(1L);
    }

    @Test
    void getMovieById_WithNonExistingId_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(movieService.getMovieById(99L)).thenThrow(
            new com.movies.exception.MovieNotFoundException(99L)
        );

        // Act & Assert
        mockMvc.perform(get("/api/movies/99")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", is("Movie with id 99 not found")));
        
        verify(movieService, times(1)).getMovieById(99L);
    }

    @Test
    void getAverageRating_WithValidId_ShouldReturnAverage() throws Exception {
        // Arrange
        when(movieService.getAverageRating(1L)).thenReturn(4.5);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("4.5"));
        
        verify(movieService, times(1)).getAverageRating(1L);
    }

    @Test
    void getAverageRating_WithNoRatings_ShouldReturnNull() throws Exception {
        // Arrange
        when(movieService.getAverageRating(2L)).thenReturn(null);

        // Act & Assert
        mockMvc.perform(get("/api/movies/2/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
        
        verify(movieService, times(1)).getAverageRating(2L);
    }

    @Test
    void getAverageRating_WithNonExistingId_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(movieService.getAverageRating(99L)).thenThrow(
            new com.movies.exception.MovieNotFoundException(99L)
        );

        // Act & Assert
        mockMvc.perform(get("/api/movies/99/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", is("Movie with id 99 not found")));
        
        verify(movieService, times(1)).getAverageRating(99L);
    }

    @Test
    void getMovieById_WithInvalidStringId_ShouldReturnBadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/abc")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", containsString("Invalid value 'abc'")));
    }

    @Test
    void getMovieById_WithSpecialCharacters_ShouldReturnBadRequest() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/123-abc")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")));
    }

    @Test
    void getMovieById_WithNegativeId_ShouldReturnBadRequest() throws Exception {
        // Arrange
        when(movieService.getMovieById(-1L)).thenThrow(
            new IllegalArgumentException("Movie ID must be a positive number")
        );

        // Act & Assert
        mockMvc.perform(get("/api/movies/-1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", is("Movie ID must be a positive number")));
        
        verify(movieService, times(1)).getMovieById(-1L);
    }

    @Test
    void getMovieById_WithZeroId_ShouldReturnBadRequest() throws Exception {
        // Arrange
        when(movieService.getMovieById(0L)).thenThrow(
            new IllegalArgumentException("Movie ID must be a positive number")
        );

        // Act & Assert
        mockMvc.perform(get("/api/movies/0")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", is("Movie ID must be a positive number")));
        
        verify(movieService, times(1)).getMovieById(0L);
    }

    @Test
    void getAverageRating_WithNegativeId_ShouldReturnBadRequest() throws Exception {
        // Arrange
        when(movieService.getAverageRating(-1L)).thenThrow(
            new IllegalArgumentException("Movie ID must be a positive number")
        );

        // Act & Assert
        mockMvc.perform(get("/api/movies/-1/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", is("Movie ID must be a positive number")));
        
        verify(movieService, times(1)).getAverageRating(-1L);
    }

    @Test
    void invalidEndpoint_ShouldReturnNotFound() throws Exception {
        // 注意：这个测试实际上测试的是Spring的404处理，不是我们的Controller
        // 如果请求的路径没有映射，Spring会返回404
        mockMvc.perform(get("/api/nonexistent")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}