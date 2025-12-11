package com.movies.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.model.Movie;
import com.movies.model.Rating;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class MovieIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateAndRetrieveMovie() throws Exception {
        // Create a movie
        Movie movie = new Movie("Test Movie", "Test Director", 2023, "Test Description");
        
        MvcResult result = mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Test Movie"))
            .andExpect(jsonPath("$.director").value("Test Director"))
            .andReturn();

        // Extract the created movie ID from response
        String response = result.getResponse().getContentAsString();
        Long movieId = objectMapper.readTree(response).get("id").asLong();

        // Retrieve the created movie
        mockMvc.perform(get("/api/movies/{id}", movieId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Test Movie"))
            .andExpect(jsonPath("$.director").value("Test Director"))
            .andExpect(jsonPath("$.releaseYear").value(2023));
    }

    @Test
    void testCreateMovieAndRating() throws Exception {
        // First create a movie
        Movie movie = new Movie("Integration Test Movie", "Integration Director", 2024, "Integration Description");
        
        MvcResult movieResult = mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
            .andExpect(status().isCreated())
            .andReturn();

        Long movieId = objectMapper.readTree(movieResult.getResponse().getContentAsString()).get("id").asLong();

        // Then create a rating for that movie
        Rating rating = new Rating(9, "Great integration test!", "Integration Tester", null);
        
        mockMvc.perform(post("/api/movies/{movieId}/ratings", movieId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(rating)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.score").value(9))
            .andExpect(jsonPath("$.reviewerName").value("Integration Tester"));

        // Get ratings for the movie
        mockMvc.perform(get("/api/movies/{movieId}/ratings", movieId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].score").value(9));
    }

    @Test
    void testUpdateMovie() throws Exception {
        // Create a movie
        Movie movie = new Movie("Original Title", "Original Director", 2020, "Original Description");
        
        MvcResult createResult = mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
            .andExpect(status().isCreated())
            .andReturn();

        Long movieId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // Update the movie
        Movie updatedMovie = new Movie("Updated Title", "Updated Director", 2021, "Updated Description");
        
        mockMvc.perform(put("/api/movies/{id}", movieId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedMovie)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Updated Title"))
            .andExpect(jsonPath("$.director").value("Updated Director"))
            .andExpect(jsonPath("$.releaseYear").value(2021));

        // Verify the update
        mockMvc.perform(get("/api/movies/{id}", movieId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Updated Title"));
    }

    @Test
    void testDeleteMovie() throws Exception {
        // Create a movie
        Movie movie = new Movie("Movie to Delete", "Director", 2023, "Description");
        
        MvcResult createResult = mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
            .andExpect(status().isCreated())
            .andReturn();

        Long movieId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // Delete the movie
        mockMvc.perform(delete("/api/movies/{id}", movieId))
            .andExpect(status().isNoContent());

        // Verify it's deleted
        mockMvc.perform(get("/api/movies/{id}", movieId))
            .andExpect(status().isNotFound());
    }

    @Test
    void testValidationErrors() throws Exception {
        // Test with invalid data
        Movie invalidMovie = new Movie("", "", 1800, "");
        
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidMovie)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors").exists());
    }

    @Test
    void testCreateMovie_YearBoundary_1888_Success() throws Exception {
        // Test minimum valid year
        Movie movie = new Movie("Old Movie", "Director", 1888, "Description");
        
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.releaseYear").value(1888));
    }

    @Test
    void testCreateMovie_YearBoundary_2100_Success() throws Exception {
        // Test maximum valid year
        Movie movie = new Movie("Future Movie", "Director", 2100, "Description");
        
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.releaseYear").value(2100));
    }

    @Test
    void testCreateMovie_YearBoundary_1887_Fails() throws Exception {
        // Test below minimum year
        Movie invalidMovie = new Movie("Title", "Director", 1887, "Description");
        
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidMovie)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateMovie_YearBoundary_2101_Fails() throws Exception {
        // Test above maximum year
        Movie invalidMovie = new Movie("Title", "Director", 2101, "Description");
        
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidMovie)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateRating_ScoreBoundary_1_Success() throws Exception {
        // Create a movie first
        Movie movie = new Movie("Test Movie", "Director", 2023, "Description");
        MvcResult movieResult = mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
            .andExpect(status().isCreated())
            .andReturn();
        
        Long movieId = objectMapper.readTree(movieResult.getResponse().getContentAsString()).get("id").asLong();
        
        // Test minimum valid score
        Rating rating = new Rating(1, "Lowest score", "Reviewer", null);
        
        mockMvc.perform(post("/api/movies/{movieId}/ratings", movieId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(rating)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.score").value(1));
    }

    @Test
    void testCreateRating_ScoreBoundary_10_Success() throws Exception {
        // Create a movie first
        Movie movie = new Movie("Test Movie", "Director", 2023, "Description");
        MvcResult movieResult = mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
            .andExpect(status().isCreated())
            .andReturn();
        
        Long movieId = objectMapper.readTree(movieResult.getResponse().getContentAsString()).get("id").asLong();
        
        // Test maximum valid score
        Rating rating = new Rating(10, "Highest score", "Reviewer", null);
        
        mockMvc.perform(post("/api/movies/{movieId}/ratings", movieId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(rating)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.score").value(10));
    }

    @Test
    void testCreateRating_ScoreBoundary_0_Fails() throws Exception {
        // Create a movie first
        Movie movie = new Movie("Test Movie", "Director", 2023, "Description");
        MvcResult movieResult = mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
            .andExpect(status().isCreated())
            .andReturn();
        
        Long movieId = objectMapper.readTree(movieResult.getResponse().getContentAsString()).get("id").asLong();
        
        // Test below minimum score
        Rating invalidRating = new Rating(0, "Invalid score", "Reviewer", null);
        
        mockMvc.perform(post("/api/movies/{movieId}/ratings", movieId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRating)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateRating_ScoreBoundary_11_Fails() throws Exception {
        // Create a movie first
        Movie movie = new Movie("Test Movie", "Director", 2023, "Description");
        MvcResult movieResult = mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie)))
            .andExpect(status().isCreated())
            .andReturn();
        
        Long movieId = objectMapper.readTree(movieResult.getResponse().getContentAsString()).get("id").asLong();
        
        // Test above maximum score
        Rating invalidRating = new Rating(11, "Invalid score", "Reviewer", null);
        
        mockMvc.perform(post("/api/movies/{movieId}/ratings", movieId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRating)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testSearchFunctionality() throws Exception {
        // Create multiple movies for search
        Movie movie1 = new Movie("The Matrix", "Wachowskis", 1999, "Sci-fi classic");
        Movie movie2 = new Movie("Matrix Reloaded", "Wachowskis", 2003, "Matrix sequel");
        Movie movie3 = new Movie("Inception", "Christopher Nolan", 2010, "Dream heist");
        
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie1)))
            .andExpect(status().isCreated());
        
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie2)))
            .andExpect(status().isCreated());
            
        mockMvc.perform(post("/api/movies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(movie3)))
            .andExpect(status().isCreated());

        // Test search by title
        mockMvc.perform(get("/api/movies/search/title")
                .param("title", "Matrix"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));

        // Test search by director
        mockMvc.perform(get("/api/movies/search/director")
                .param("director", "Wachowskis"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }
}
