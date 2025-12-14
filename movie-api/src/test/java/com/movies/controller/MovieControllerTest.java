package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.model.Movie;
import com.movies.model.Rating;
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
import java.util.Optional;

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
    private Rating testRating;

    @BeforeEach
    void setUp() {
        testMovie = new Movie("The Matrix", "Wachowski Brothers", 
                LocalDate.of(1999, 3, 31), 136);
        testMovie.setId(1L);

        testRating = new Rating(9, "Excellent movie!", testMovie);
        testRating.setId(1L);
    }

    @Test
    void testGetAllMovies_ShouldReturnListOfMovies() throws Exception {
        // Arrange
        List<Movie> movies = Arrays.asList(testMovie);
        when(movieService.getAllMovies()).thenReturn(movies);

        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].title").value("The Matrix"))
                .andExpect(jsonPath("$[0].director").value("Wachowski Brothers"));

        verify(movieService, times(1)).getAllMovies();
    }

    @Test
    void testGetMovieById_WhenMovieExists_ShouldReturnMovie() throws Exception {
        // Arrange
        when(movieService.getMovieById(1L)).thenReturn(Optional.of(testMovie));

        // Act & Assert
        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("The Matrix"))
                .andExpect(jsonPath("$.director").value("Wachowski Brothers"));

        verify(movieService, times(1)).getMovieById(1L);
    }

    @Test
    void testGetMovieById_WhenMovieDoesNotExist_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(movieService.getMovieById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/movies/999"))
                .andExpect(status().isNotFound());

        verify(movieService, times(1)).getMovieById(999L);
    }

    @Test
    void testCreateMovie_WithValidData_ShouldReturnCreatedMovie() throws Exception {
        // Arrange
        Movie newMovie = new Movie("Inception", "Christopher Nolan", 
                LocalDate.of(2010, 7, 16), 148);
        when(movieService.createMovie(any(Movie.class))).thenReturn(newMovie);

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newMovie)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Inception"))
                .andExpect(jsonPath("$.director").value("Christopher Nolan"));

        verify(movieService, times(1)).createMovie(any(Movie.class));
    }

    @Test
    void testCreateMovie_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Movie invalidMovie = new Movie("", "", null, -10);

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidMovie)))
                .andExpect(status().isBadRequest());

        verify(movieService, never()).createMovie(any());
    }

    @Test
    void testUpdateMovie_WhenMovieExists_ShouldReturnUpdatedMovie() throws Exception {
        // Arrange
        Movie updatedMovie = new Movie("The Matrix Reloaded", "Wachowski Brothers", 
                LocalDate.of(2003, 5, 15), 138);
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
    void testUpdateMovie_WhenMovieDoesNotExist_ShouldReturnNotFound() throws Exception {
        // Arrange
        Movie updatedMovie = new Movie("New Title", "New Director", 
                LocalDate.now(), 120);
        when(movieService.updateMovie(eq(999L), any(Movie.class)))
                .thenThrow(new RuntimeException("Movie not found"));

        // Act & Assert
        mockMvc.perform(put("/api/movies/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedMovie)))
                .andExpect(status().isNotFound());

        verify(movieService, times(1)).updateMovie(eq(999L), any(Movie.class));
    }

    @Test
    void testDeleteMovie_WhenMovieExists_ShouldReturnNoContent() throws Exception {
        // Arrange
        doNothing().when(movieService).deleteMovie(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/movies/1"))
                .andExpect(status().isNoContent());

        verify(movieService, times(1)).deleteMovie(1L);
    }

    @Test
    void testDeleteMovie_WhenMovieDoesNotExist_ShouldReturnNotFound() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Movie not found")).when(movieService).deleteMovie(999L);

        // Act & Assert
        mockMvc.perform(delete("/api/movies/999"))
                .andExpect(status().isNotFound());

        verify(movieService, times(1)).deleteMovie(999L);
    }

    @Test
    void testGetRatingsByMovieId_ShouldReturnListOfRatings() throws Exception {
        // Arrange
        List<Rating> ratings = Arrays.asList(testRating);
        when(ratingService.getRatingsByMovieId(1L)).thenReturn(ratings);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1/ratings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].score").value(9))
                .andExpect(jsonPath("$[0].comment").value("Excellent movie!"));

        verify(ratingService, times(1)).getRatingsByMovieId(1L);
    }

    @Test
    void testCreateRating_WithValidData_ShouldReturnCreatedRating() throws Exception {
        // Arrange
        Rating newRating = new Rating(8, "Great film", testMovie);
        when(ratingService.createRating(eq(1L), any(Rating.class))).thenReturn(newRating);

        // Act & Assert
        mockMvc.perform(post("/api/movies/1/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newRating)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(8))
                .andExpect(jsonPath("$.comment").value("Great film"));

        verify(ratingService, times(1)).createRating(eq(1L), any(Rating.class));
    }

    @Test
    void testCreateRating_WithInvalidScore_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Rating invalidRating = new Rating(15, "Invalid score", testMovie);

        // Act & Assert
        mockMvc.perform(post("/api/movies/1/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRating)))
                .andExpect(status().isBadRequest());

        verify(ratingService, never()).createRating(any(), any());
    }

    @Test
    void testCreateRating_WhenMovieDoesNotExist_ShouldReturnNotFound() throws Exception {
        // Arrange
        Rating newRating = new Rating(8, "Great film", testMovie);
        when(ratingService.createRating(eq(999L), any(Rating.class)))
                .thenThrow(new RuntimeException("Movie not found"));

        // Act & Assert
        mockMvc.perform(post("/api/movies/999/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newRating)))
                .andExpect(status().isNotFound());

        verify(ratingService, times(1)).createRating(eq(999L), any(Rating.class));
    }
}

