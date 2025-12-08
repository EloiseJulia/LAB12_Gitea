package com.movies.movie_api.controller;

import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("MovieController Integration Tests")
class MovieControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @BeforeEach
    void setUp() {
        // Clean database before each test
        ratingRepository.deleteAll();
        movieRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /api/movies should return all movies with their ratings")
    void getAllMovies_ShouldReturnAllMoviesWithRatings() throws Exception {
        // Arrange
        Movie movie1 = new Movie("The Matrix", "Wachowski Brothers", 1999, "Sci-Fi");
        Movie movie2 = new Movie("Pulp Fiction", "Quentin Tarantino", 1994, "Crime");
        movie1 = movieRepository.save(movie1);
        movie2 = movieRepository.save(movie2);

        Rating rating1 = new Rating(movie1, "User1", 5, "Amazing");
        rating1.setCreatedAt(LocalDateTime.now());
        Rating rating2 = new Rating(movie1, "User2", 4, "Great");
        rating2.setCreatedAt(LocalDateTime.now());
        ratingRepository.save(rating1);
        ratingRepository.save(rating2);

        // Act & Assert
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("The Matrix")))
                .andExpect(jsonPath("$[0].director", is("Wachowski Brothers")))
                .andExpect(jsonPath("$[0].releaseYear", is(1999)))
                .andExpect(jsonPath("$[0].genre", is("Sci-Fi")))
                .andExpect(jsonPath("$[0].averageRating", is(4.5)))
                .andExpect(jsonPath("$[0].totalRatings", is(2)))
                .andExpect(jsonPath("$[1].title", is("Pulp Fiction")))
                .andExpect(jsonPath("$[1].averageRating", nullValue()))
                .andExpect(jsonPath("$[1].totalRatings", is(0)));
    }

    @Test
    @DisplayName("GET /api/movies/{id} should return movie by ID when exists")
    void getMovieById_WhenMovieExists_ShouldReturnMovie() throws Exception {
        // Arrange
        Movie movie = new Movie("Interstellar", "Christopher Nolan", 2014, "Sci-Fi");
        movie = movieRepository.save(movie);

        Rating rating = new Rating(movie, "SpaceFan", 5, "Epic");
        rating.setCreatedAt(LocalDateTime.now());
        ratingRepository.save(rating);

        // Act & Assert
        mockMvc.perform(get("/api/movies/" + movie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(movie.getId().intValue())))
                .andExpect(jsonPath("$.title", is("Interstellar")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")))
                .andExpect(jsonPath("$.releaseYear", is(2014)))
                .andExpect(jsonPath("$.genre", is("Sci-Fi")))
                .andExpect(jsonPath("$.averageRating", is(5.0)))
                .andExpect(jsonPath("$.totalRatings", is(1)));
    }

    @Test
    @DisplayName("GET /api/movies/{id} should return 404 when movie does not exist")
    void getMovieById_WhenMovieDoesNotExist_ShouldReturn404() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Movie with id 999 not found")));
    }

    @Test
    @DisplayName("GET /api/movies/{id}/average should return average rating")
    void getAverageRating_WhenMovieHasRatings_ShouldReturnAverage() throws Exception {
        // Arrange
        Movie movie = new Movie("The Dark Knight", "Christopher Nolan", 2008, "Action");
        movie = movieRepository.save(movie);

        Rating rating1 = new Rating(movie, "BatmanFan", 5, "Best superhero movie");
        rating1.setCreatedAt(LocalDateTime.now());
        Rating rating2 = new Rating(movie, "MovieCritic", 4, "Very good");
        rating2.setCreatedAt(LocalDateTime.now());
        Rating rating3 = new Rating(movie, "CasualViewer", 5, "Loved it");
        rating3.setCreatedAt(LocalDateTime.now());
        ratingRepository.save(rating1);
        ratingRepository.save(rating2);
        ratingRepository.save(rating3);

        // Act & Assert - Average should be (5 + 4 + 5) / 3 = 4.666...
        mockMvc.perform(get("/api/movies/" + movie.getId() + "/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", closeTo(4.67, 0.01)));
    }

    @Test
    @DisplayName("GET /api/movies/{id}/average should return null when no ratings")
    void getAverageRating_WhenNoRatings_ShouldReturnNull() throws Exception {
        // Arrange
        Movie movie = new Movie("New Release", "Unknown Director", 2024, "Drama");
        movie = movieRepository.save(movie);

        // Act & Assert
        mockMvc.perform(get("/api/movies/" + movie.getId() + "/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/movies/{id}/average should return 404 for non-existent movie")
    void getAverageRating_WhenMovieDoesNotExist_ShouldReturn404() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/999/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Movie with id 999 not found")));
    }
}
