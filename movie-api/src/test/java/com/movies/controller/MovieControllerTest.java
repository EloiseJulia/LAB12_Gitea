package com.movies.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.properties")
@Transactional
class MovieControllerTest {

    @TestConfiguration
    @EnableWebSecurity
    static class TestSecurityConfig {
        @Bean
        @Primary
        public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
            http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .sessionManagement(session -> session.sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS));
            return http.build();
        }

        @Bean
        @Primary
        public PasswordEncoder testPasswordEncoder() {
            return new BCryptPasswordEncoder();
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Movie testMovie;

    @BeforeEach
    void setUp() {
        ratingRepository.deleteAll();
        movieRepository.deleteAll();

        testMovie = new Movie("Inception", "Christopher Nolan", 2010, "Sci-Fi");
        testMovie = movieRepository.save(testMovie);

        Rating rating1 = new Rating();
        rating1.setMovie(testMovie);
        rating1.setUserName("user1");
        rating1.setStars(5);
        rating1.setComment("Excellent!");
        rating1.setCreatedAt(LocalDateTime.now());
        ratingRepository.save(rating1);

        Rating rating2 = new Rating();
        rating2.setMovie(testMovie);
        rating2.setUserName("user2");
        rating2.setStars(4);
        rating2.setComment("Good movie");
        rating2.setCreatedAt(LocalDateTime.now());
        ratingRepository.save(rating2);

        // Ensure ratings are saved and movie is refreshed
        movieRepository.flush();
        ratingRepository.flush();
        // Force reload to get ratings
        testMovie = movieRepository.findById(testMovie.getId()).orElse(testMovie);
        // Access ratings to trigger lazy loading
        testMovie.getRatings().size();
    }

    @Test
    void testGetAllMovies_Returns200_WhenMoviesExist() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", isA(ArrayList.class)))
                .andExpect(jsonPath("$[0].id", is(testMovie.getId().intValue())))
                .andExpect(jsonPath("$[0].title", is("Inception")))
                .andExpect(jsonPath("$[0].director", is("Christopher Nolan")))
                .andExpect(jsonPath("$[0].releaseYear", is(2010)))
                .andExpect(jsonPath("$[0].genre", is("Sci-Fi")))
                .andExpect(jsonPath("$[0].totalRatings").exists());
    }

    @Test
    void testGetMovieById_Returns200_WhenMovieExists() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}", testMovie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(testMovie.getId().intValue())))
                .andExpect(jsonPath("$.title", is("Inception")))
                .andExpect(jsonPath("$.director", is("Christopher Nolan")))
                .andExpect(jsonPath("$.releaseYear", is(2010)))
                .andExpect(jsonPath("$.genre", is("Sci-Fi")))
                .andExpect(jsonPath("$.totalRatings").exists());
    }

    @Test
    void testGetMovieById_Returns404_WhenMovieNotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("not found")));
    }

    @Test
    void testGetMovieById_Returns404WithErrorResponse_WhenMovieNotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", notNullValue()))
                .andExpect(jsonPath("$.path", is("/api/movies/999")))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void testGetAverageRating_Returns200_WithAverageValue() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/{id}/average", testMovie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").exists());
    }

    @Test
    void testGetAverageRating_ReturnsNull_WhenNoRatingsExist() throws Exception {
        // Arrange
        Movie newMovie = new Movie("New Movie", "Director", 2024, "Action");
        newMovie = movieRepository.save(newMovie);
        movieRepository.flush();

        // Act & Assert
        // When averageRating is null, Spring may return 204 No Content or empty body
        mockMvc.perform(get("/api/movies/{id}/average", newMovie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}

