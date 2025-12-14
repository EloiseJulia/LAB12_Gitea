package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.entity.Movie;
import com.movies.entity.Rating;
import com.movies.exception.MovieNotFoundException;
import com.movies.service.MovieService;
import com.movies.service.RatingService;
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

    @MockBean
    private RatingService ratingService;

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
    void getAllMovies_ShouldReturnListOfMovies() throws Exception {
        // Arrange
        Movie movie2 = new Movie();
        movie2.setId(2L);
        movie2.setTitle("Inception");
        movie2.setDirector("Christopher Nolan");
        movie2.setReleaseDate(LocalDate.of(2010, 7, 16));
        movie2.setDuration(148);

        List<Movie> movies = Arrays.asList(testMovie, movie2);
        when(movieService.getAllMovies()).thenReturn(movies);

        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("The Matrix"))
                .andExpect(jsonPath("$[1].title").value("Inception"));

        verify(movieService, times(1)).getAllMovies();
    }

    @Test
    void getMovieById_WhenMovieExists_ShouldReturnMovie() throws Exception {
        // Arrange
        when(movieService.getMovieById(1L)).thenReturn(testMovie);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("The Matrix"))
                .andExpect(jsonPath("$.director").value("Wachowski Brothers"));

        verify(movieService, times(1)).getMovieById(1L);
    }

    @Test
    void getMovieById_WhenMovieNotExists_ShouldReturn404() throws Exception {
        // Arrange
        when(movieService.getMovieById(999L))
                .thenThrow(new MovieNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(get("/api/movies/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());

        verify(movieService, times(1)).getMovieById(999L);
    }

    @Test
    void createMovie_WithValidData_ShouldReturnCreatedMovie() throws Exception {
        // Arrange
        Movie newMovie = new Movie();
        newMovie.setTitle("Interstellar");
        newMovie.setDirector("Christopher Nolan");
        newMovie.setReleaseDate(LocalDate.of(2014, 11, 7));
        newMovie.setDuration(169);

        Movie savedMovie = new Movie();
        savedMovie.setId(3L);
        savedMovie.setTitle("Interstellar");
        savedMovie.setDirector("Christopher Nolan");
        savedMovie.setReleaseDate(LocalDate.of(2014, 11, 7));
        savedMovie.setDuration(169);

        when(movieService.createMovie(any(Movie.class))).thenReturn(savedMovie);

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newMovie)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.title").value("Interstellar"));

        verify(movieService, times(1)).createMovie(any(Movie.class));
    }

    @Test
    void createMovie_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Movie invalidMovie = new Movie();
        // Missing required fields

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidMovie)))
                .andExpect(status().isBadRequest());

        verify(movieService, never()).createMovie(any());
    }

    @Test
    void createRating_WithValidData_ShouldReturnCreatedRating() throws Exception {
        // Arrange
        Rating newRating = new Rating();
        newRating.setScore(9);
        newRating.setComment("Amazing movie!");

        Rating savedRating = new Rating();
        savedRating.setId(1L);
        savedRating.setScore(9);
        savedRating.setComment("Amazing movie!");

        when(ratingService.createRating(eq(1L), any(Rating.class))).thenReturn(savedRating);

        // Act & Assert
        mockMvc.perform(post("/api/movies/1/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newRating)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(9))
                .andExpect(jsonPath("$.comment").value("Amazing movie!"));

        verify(ratingService, times(1)).createRating(eq(1L), any(Rating.class));
    }
}

