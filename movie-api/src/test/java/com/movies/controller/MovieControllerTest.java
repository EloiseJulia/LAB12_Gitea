package com.movies.controller;

import com.movies.dto.MovieResponse;
import com.movies.exception.MovieNotFoundException;
import com.movies.repository.MovieRepository;
import com.movies.service.MovieService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@WebMvcTest(MovieController.class)
@DisplayName("MovieController Integration Tests")
public class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MovieService movieService;

    @MockBean
    private MovieRepository movieRepository;

    private static final String API_BASE = "/api/movies";

    private MovieResponse createMovieResponse(Long id, String title, String director, Integer year, String genre, Double avgRating, Integer totalRatings) {
        MovieResponse movie = new MovieResponse();
        movie.setId(id);
        movie.setTitle(title);
        movie.setDirector(director);
        movie.setReleaseYear(year);
        movie.setGenre(genre);
        movie.setAverageRating(avgRating);
        movie.setTotalRatings(totalRatings);
        return movie;
    }

    @Test
    @DisplayName("GET /api/movies should return list of movies")
    void getAllMovies_ShouldReturnOkAndListOfMovies() throws Exception {
        MovieResponse movie1 = createMovieResponse(1L, "Movie A", "Dir X", 2000, "Action", 5.0, 100);
        MovieResponse movie2 = createMovieResponse(2L, "Movie B", "Dir Y", 2010, "Comedy", null, 0);
        List<MovieResponse> mockResponses = Arrays.asList(movie1, movie2);

        when(movieService.getAllMovies()).thenReturn(mockResponses);

        mockMvc.perform(get(API_BASE)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Movie A")))
                .andExpect(jsonPath("$[1].averageRating").isEmpty());

        verify(movieService, times(1)).getAllMovies();
    }

    @Test
    @DisplayName("GET /api/movies should return empty list when no movies exist")
    void getAllMovies_ShouldReturnEmptyList() throws Exception {
        when(movieService.getAllMovies()).thenReturn(Collections.emptyList());

        mockMvc.perform(get(API_BASE)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(movieService, times(1)).getAllMovies();
    }

    @Test
    @DisplayName("GET /api/movies/{id} should return single movie")
    void getMovieById_ShouldReturnOkAndSingleMovie() throws Exception {
        Long movieId = 10L;
        MovieResponse movie = createMovieResponse(movieId, "The Matrix", "Wachowskis", 1999, "Sci-Fi", 4.8, 500);
        when(movieService.getMovieById(movieId)).thenReturn(movie);

        mockMvc.perform(get(API_BASE + "/{id}", movieId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("The Matrix")))
                .andExpect(jsonPath("$.averageRating", is(4.8)));

        verify(movieService, times(1)).getMovieById(movieId);
    }

    @Test
    @DisplayName("GET /api/movies/{id} should return 404 Not Found when ID does not exist")
    void getMovieById_ShouldReturnNotFound_WhenMovieDoesNotExist() throws Exception {
        Long nonExistentId = 99L;
        when(movieService.getMovieById(nonExistentId))
                .thenThrow(new MovieNotFoundException(nonExistentId));

        mockMvc.perform(get(API_BASE + "/{id}", nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(movieService, times(1)).getMovieById(nonExistentId);
    }

    @Test
    @DisplayName("GET /api/movies/{id}/average should return 404 Not Found when ID does not exist")
    void getAverageRating_ShouldReturnNotFound_WhenMovieDoesNotExist() throws Exception {
        Long nonExistentId = 99L;
        when(movieService.getAverageRating(nonExistentId))
                .thenThrow(new MovieNotFoundException(nonExistentId));

        mockMvc.perform(get(API_BASE + "/{id}/average", nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(movieService, times(1)).getAverageRating(nonExistentId);
    }

    @Test
    @DisplayName("GET /api/movies/{id}/average should return calculated average")
    void getAverageRating_ShouldReturnOkAndAverageValue() throws Exception {
        Long movieId = 1L;
        Double expectedAverage = 4.25;
        when(movieService.getAverageRating(movieId)).thenReturn(expectedAverage);

        mockMvc.perform(get(API_BASE + "/{id}/average", movieId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(String.valueOf(expectedAverage)));

        verify(movieService, times(1)).getAverageRating(movieId);
    }
}