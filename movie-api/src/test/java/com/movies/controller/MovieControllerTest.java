package com.movies.movie.controller;

import com.movies.movie.model.Movie;
import com.movies.movie.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MovieControllerIntegrationTest {

    @LocalServerPort
    private int port;

    private RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private MovieRepository movieRepository;

    @BeforeEach
    void setup() {
        movieRepository.deleteAll();
    }

    @Test
    void getAllMovies_returnsOk() {
        Movie movie = new Movie("Zootopia2", "Byron Howard", 2025, "Animation");
        movieRepository.save(movie);

        ResponseEntity<Movie[]> response = restTemplate.getForEntity("http://localhost:" + port + "/api/movies",
                Movie[].class);

        assertEquals(200, response.getStatusCode().value());
        Movie[] body = response.getBody();
        assertNotNull(body);
        assertTrue(body.length >= 1);
    }

    @Test
    void getMovieById_returnsMovie() {
        Movie movie = new Movie("Zootopia", "Byron Howard", 2016, "Animation");
        Movie saved = movieRepository.save(movie);

        ResponseEntity<Movie> response = restTemplate
                .getForEntity("http://localhost:" + port + "/api/movies/" + saved.getId(), Movie.class);

        assertEquals(200, response.getStatusCode().value());
        Movie body = response.getBody();
        assertNotNull(body);
        assertEquals("Zootopia", body.getTitle());
    }
}
