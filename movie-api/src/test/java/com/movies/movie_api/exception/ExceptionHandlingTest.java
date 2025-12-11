package com.movies.movie_api.exception;

import com.movies.movie_api.controller.MovieController;
import com.movies.movie_api.controller.RatingController;
import com.movies.movie_api.dto.AddRatingRequest;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.repository.MovieRepository;
import com.movies.movie_api.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser // Mock authenticated user for all tests in this class
@DisplayName("Exception Handling Integration Tests")
class ExceptionHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @BeforeEach
    void setUp() {
        ratingRepository.deleteAll();
        movieRepository.deleteAll();
    }

    @Test
    @DisplayName("Should return 404 with error message when movie not found")
    void movieNotFound_ShouldReturn404WithErrorMessage() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Movie with id 999 not found")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("Should return 404 when getting average rating for non-existent movie")
    void getAverageRating_MovieNotFound_ShouldReturn404() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/movies/888/average")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Movie with id 888 not found")));
    }

    @Test
    @DisplayName("Should return 404 when getting ratings for non-existent movie")
    void getRatings_MovieNotFound_ShouldReturn404() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/ratings/movie/777")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Movie with id 777 not found")));
    }

    @Test
    @DisplayName("Should return 400 with error message for invalid rating value - too low")
    void addRating_InvalidRatingTooLow_ShouldReturn400() throws Exception {
        // Arrange
        Movie movie = new Movie("Test Movie", "Test Director", 2024, "Drama");
        movie = movieRepository.save(movie);

        String invalidRatingJson = String.format("""
                {
                    "movieId": %d,
                    "userName": "TestUser",
                    "stars": 0,
                    "comment": "Invalid rating"
                }
                """, movie.getId());

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRatingJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("at least 1 star")));
    }

    @Test
    @DisplayName("Should return 400 with error message for invalid rating value - too high")
    void addRating_InvalidRatingTooHigh_ShouldReturn400() throws Exception {
        // Arrange
        Movie movie = new Movie("Test Movie 2", "Test Director 2", 2024, "Action");
        movie = movieRepository.save(movie);

        String invalidRatingJson = String.format("""
                {
                    "movieId": %d,
                    "userName": "TestUser",
                    "stars": 6,
                    "comment": "Invalid rating"
                }
                """, movie.getId());

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRatingJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("at most 5 stars")));
    }

    @Test
    @DisplayName("Should return 404 when adding rating to non-existent movie")
    void addRating_MovieNotFound_ShouldReturn404() throws Exception {
        // Arrange
        String ratingJson = """
                {
                    "movieId": 999,
                    "userName": "TestUser",
                    "stars": 5,
                    "comment": "Great movie!"
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(ratingJson))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Movie with id 999 not found")));
    }

    @Test
    @DisplayName("Should return 400 for missing required fields in rating request")
    void addRating_MissingRequiredFields_ShouldReturn400() throws Exception {
        // Arrange - Missing userName and stars
        String invalidJson = """
                {
                    "movieId": 1,
                    "comment": "Missing required fields"
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/api/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}
