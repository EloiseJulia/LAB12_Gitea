package com.example.movie.controller;

import com.example.movie.dto.MovieResponse;
import com.example.movie.repository.MovieRepository;
import com.example.movie.service.MovieService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovieController.class)
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=none",
    "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration"
})
@WithMockUser
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;
    
    @MockBean
    private MovieRepository movieRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllMovies_shouldReturnMovies() throws Exception {
        // Arrangement
        List<MovieResponse> movies = Arrays.asList(
            new MovieResponse(1L, "Amelie", "Jean-Pierre Jeunet", 2001, "Romance", 4.5, 10),
            new MovieResponse(2L, "Inception", "Christopher Nolan", 2010, "Sci-Fi", 4.8, 15)
        );
        when(movieService.getAllMovies()).thenReturn(movies);

        // Act & Assert
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(movies)));
    }

    @Test
    void getMovieById_shouldReturnMovie() throws Exception {
        // Arrangement
        MovieResponse movie = new MovieResponse(1L, "Amelie", "Jean-Pierre Jeunet", 2001, "Romance", 4.5, 10);
        when(movieService.getMovieById(1L)).thenReturn(movie);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Amelie"))
                .andExpect(jsonPath("$.director").value("Jean-Pierre Jeunet"));
    }

    @Test
    void getAverageRating_shouldReturnAverage() throws Exception {
        // Arrange
        Double averageRating = 4.5;
        when(movieService.getAverageRating(1L)).thenReturn(averageRating);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("4.5"));
    }
}