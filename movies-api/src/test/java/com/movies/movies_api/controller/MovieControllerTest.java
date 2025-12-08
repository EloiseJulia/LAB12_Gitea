package com.movies.movies_api.controller;

import com.movies.movies_api.dto.MovieResponse;
import com.movies.movies_api.exception.MovieNotFoundException;
import com.movies.movies_api.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovieService movieService;

    @Test
    void testGetAllMovies() throws Exception {
        MovieResponse response = new MovieResponse(1L, "Test Movie", "Director", 2024, "Drama", 5.0, 10);
        
        when(movieService.getAllMovies()).thenReturn(Arrays.asList(response));

        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Movie"))
                .andExpect(jsonPath("$[0].releaseYear").value(2024));
    }

    @Test
    void testGetMovieById_Success() throws Exception {
        MovieResponse response = new MovieResponse(1L, "Target Movie", "Director", 2024, "Action", 4.5, 100);
        
        when(movieService.getMovieById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Target Movie"));
    }

    @Test
    void testGetMovieById_NotFound() throws Exception {
        when(movieService.getMovieById(999L)).thenThrow(new MovieNotFoundException(999L));

        mockMvc.perform(get("/api/movies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value("/api/movies/999"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testDeleteMovie_Success() throws Exception {
        mockMvc.perform(delete("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Movie deleted successfully"));
    }
}