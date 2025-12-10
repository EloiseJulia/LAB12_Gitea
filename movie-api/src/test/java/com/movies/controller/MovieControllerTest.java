package com.movies.controller;

import com.movies.model.Movie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MovieControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void createAndGetMovie_integration() {
        Movie movie = new Movie("Integration", 2021);

        ResponseEntity<Movie> post = restTemplate.postForEntity("/movies", movie, Movie.class);
        assertThat(post.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Movie body = post.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getTitle()).isEqualTo("Integration");

        ResponseEntity<Movie> get = restTemplate.getForEntity("/movies/" + body.getId(), Movie.class);
        assertThat(get.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    void getNonExisting_returns404() {
        ResponseEntity<Movie> get = restTemplate.getForEntity("/movies/999999", Movie.class);
        assertThat(get.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
