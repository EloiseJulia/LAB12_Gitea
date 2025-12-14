package com.movies.movie_api.controller;

import com.movies.movie_api.model.Movie;
import com.movies.movie_api.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class MovieControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @BeforeEach
    void setUp() {
        movieRepository.deleteAll();
        Movie movie1 = new Movie("The Shawshank Redemption", "Frank Darabont", 1994, "Drama");
        movieRepository.save(movie1);
    }

    @Test
    @DisplayName("Integration: Should return all movies")
    @WithMockUser(username = "admin") 
    void shouldReturnAllMovies() throws Exception {
        mockMvc.perform(get("/api/movies")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("The Shawshank Redemption")));
    }

    @Test
    @DisplayName("Integration: Should return movie by ID")
    @WithMockUser(username = "admin")
    void shouldReturnMovieById() throws Exception {
        Movie savedMovie = movieRepository.findAll().get(0);

        mockMvc.perform(get("/api/movies/" + savedMovie.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("The Shawshank Redemption")))
                .andExpect(jsonPath("$.director", is("Frank Darabont")))
                .andExpect(jsonPath("$.releaseYear", is(1994)));
    }


    @Test
    @DisplayName("Integration: Should return 404 when movie not found")
    @WithMockUser(username = "admin")
    void shouldReturn404WhenMovieNotFound() throws Exception {
        mockMvc.perform(get("/api/movies/99999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound()); 
    }
}