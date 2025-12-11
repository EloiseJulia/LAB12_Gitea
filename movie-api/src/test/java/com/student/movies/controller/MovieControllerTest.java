package com.student.movies.controller;

import com.student.movies.MoviesApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = MoviesApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MovieControllerTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void getAllMovies_returnsOk() {
        ResponseEntity<String> resp = rest.getForEntity("/api/movies", String.class);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertNotNull(resp.getBody());
    }

    @Test
    void getMovieByInvalidId_returns404() {
        ResponseEntity<String> resp = rest.getForEntity("/api/movies/999999", String.class);
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }
}
