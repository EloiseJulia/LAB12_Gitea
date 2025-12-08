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
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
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

    @MockBean
    private RatingService ratingService;

    private Movie movie1;
    private Movie movie2;
    private Rating rating1;

    @BeforeEach
    void setUp() {
        movie1 = Movie.builder()
                .id(1L)
                .title("Inception")
                .director("Christopher Nolan")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .build();

        movie2 = Movie.builder()
                .id(2L)
                .title("The Matrix")
                .director("The Wachowskis")
                .releaseDate(LocalDate.of(1999, 3, 31))
                .build();

        rating1 = Rating.builder()
                .id(1L)
                .score(9)
                .comment("Mind-blowing!")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void getAllMovies_ShouldReturnAllMovies() throws Exception {
        // Arrange
        List<Movie> movies = Arrays.asList(movie1, movie2);
        when(movieService.getAllMovies()).thenReturn(movies);

        // Act & Assert
        mockMvc.perform(get("/api/movies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Inception")))
                .andExpect(jsonPath("$[1].title", is("The Matrix")))
                .andExpect(jsonPath("$[0].director", is("Christopher Nolan")))
                .andExpect(jsonPath("$[1].director", is("The Wachowskis")));

        verify(movieService, times(1)).getAllMovies();
    }

    @Test
    void getMovieById_WithValidId_ShouldReturnMovie() throws Exception {
        // Arrange
        when(movieService.getMovieById(1L)).thenReturn(movie1);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.title", is("Inception")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")));

        verify(movieService, times(1)).getMovieById(1L);
    }

    @Test
    void getMovieById_WithInvalidId_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(movieService.getMovieById(99L))
                .thenThrow(new com.movies.exception.ResourceNotFoundException("Movie not found with id: 99"));

        // Act & Assert
        mockMvc.perform(get("/api/movies/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("Movie not found with id: 99")));

        verify(movieService, times(1)).getMovieById(99L);
    }

    @Test
    void createMovie_WithValidData_ShouldReturnCreatedMovie() throws Exception {
        // Arrange
        Movie newMovie = Movie.builder()
                .title("Interstellar")
                .director("Christopher Nolan")
                .releaseDate(LocalDate.of(2014, 11, 7))
                .build();

        Movie savedMovie = Movie.builder()
                .id(3L)
                .title("Interstellar")
                .director("Christopher Nolan")
                .releaseDate(LocalDate.of(2014, 11, 7))
                .build();

        when(movieService.createMovie(any(Movie.class))).thenReturn(savedMovie);

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newMovie)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(3)))
                .andExpect(jsonPath("$.title", is("Interstellar")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")));

        verify(movieService, times(1)).createMovie(any(Movie.class));
    }

    @Test
    void createMovie_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Movie invalidMovie = Movie.builder()
                .title("")  // Empty title should fail validation
                .director("")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/movies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidMovie)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title", containsString("Title")))
                .andExpect(jsonPath("$.director", is("Director name must be between 1 and 100 characters")));

        verify(movieService, never()).createMovie(any());
    }

    @Test
    void updateMovie_WithValidData_ShouldReturnUpdatedMovie() throws Exception {
        // Arrange
        Movie updatedMovie = Movie.builder()
                .title("Inception Updated")
                .director("Christopher Nolan Updated")
                .releaseDate(LocalDate.of(2010, 7, 16))
                .build();

        when(movieService.updateMovie(eq(1L), any(Movie.class))).thenReturn(updatedMovie);

        // Act & Assert
        mockMvc.perform(put("/api/movies/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedMovie)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Inception Updated")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan Updated")));

        verify(movieService, times(1)).updateMovie(eq(1L), any(Movie.class));
    }

    @Test
    void deleteMovie_WithValidId_ShouldReturnNoContent() throws Exception {
        // Arrange
        doNothing().when(movieService).deleteMovie(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/movies/1"))
                .andExpect(status().isNoContent());

        verify(movieService, times(1)).deleteMovie(1L);
    }

    @Test
    void searchMoviesByTitle_ShouldReturnMatchingMovies() throws Exception {
        // Arrange
        List<Movie> movies = Arrays.asList(movie1);
        when(movieService.searchMoviesByTitle("inception")).thenReturn(movies);

        // Act & Assert
        mockMvc.perform(get("/api/movies/search")
                        .param("title", "inception"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Inception")));

        verify(movieService, times(1)).searchMoviesByTitle("inception");
    }

    @Test
    void getMovieRatings_ShouldReturnAllRatingsForMovie() throws Exception {
        // Arrange
        List<Rating> ratings = Arrays.asList(rating1);
        when(ratingService.getRatingsByMovieId(1L)).thenReturn(ratings);

        // Act & Assert
        mockMvc.perform(get("/api/movies/1/ratings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].score", is(9)))
                .andExpect(jsonPath("$[0].comment", is("Mind-blowing!")));

        verify(ratingService, times(1)).getRatingsByMovieId(1L);
    }

    @Test
    void addRatingToMovie_WithValidData_ShouldReturnCreatedRating() throws Exception {
        // Arrange
        Rating newRating = Rating.builder()
                .score(10)
                .comment("Masterpiece!")
                .build();

        Rating savedRating = Rating.builder()
                .id(2L)
                .score(10)
                .comment("Masterpiece!")
                .build();

        when(ratingService.addRatingToMovie(eq(1L), any(Rating.class))).thenReturn(savedRating);

        // Act & Assert
        mockMvc.perform(post("/api/movies/1/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newRating)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(2)))
                .andExpect(jsonPath("$.score", is(10)))
                .andExpect(jsonPath("$.comment", is("Masterpiece!")));

        verify(ratingService, times(1)).addRatingToMovie(eq(1L), any(Rating.class));
    }

    @Test
    void addRatingToMovie_WithInvalidScore_ShouldReturnBadRequest() throws Exception {
        // Arrange
        Rating invalidRating = Rating.builder()
                .score(15)  // Score > 10 should fail validation
                .comment("Too high score")
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/movies/1/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRating)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.score", is("Score must be at most 10")));

        verify(ratingService, never()).addRatingToMovie(anyLong(), any());
    }
}
