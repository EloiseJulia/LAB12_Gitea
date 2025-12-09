package com.movies.controller;

import com.movies.dto.MovieResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class MovieControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void getAllMovies_shouldReturnSeededMovies() {
        ResponseEntity<MovieResponse[]> resp = restTemplate.getForEntity("/api/movies", MovieResponse[].class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        MovieResponse[] body = resp.getBody();
        assertThat(body).isNotNull();
        assertThat(body.length).isGreaterThanOrEqualTo(1);
    }
}
