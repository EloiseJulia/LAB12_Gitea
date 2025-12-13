package com.movie.movie_project;

import com.movie.movie_project.dto.AddRatingRequest;
import com.movie.movie_project.dto.MovieResponse;
import com.movie.movie_project.dto.RatingResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ApiIntegrationTests {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    public void testGetAllMovies() {
        ResponseEntity<MovieResponse[]> response = restTemplate.getForEntity("/api/movies", MovieResponse[].class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        MovieResponse[] body = response.getBody();
        assertNotNull(body);
        assertThat(body).isNotNull();
        assertThat(body.length).isGreaterThanOrEqualTo(3);
    }

    @Test
    public void testGetMovieByIdFound() {
        ResponseEntity<MovieResponse> response = restTemplate.getForEntity("/api/movies/1", MovieResponse.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        MovieResponse body = response.getBody();
        assertNotNull(body);
        assertThat(body).isNotNull();
        assertThat(body.getId()).isNotNull();
    }

    @Test
    public void testGetMovieByIdNotFound() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/movies/999", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    public void testAddRatingAndGetByMovie() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("IntegrationTester");
        request.setStars(4);
        request.setComment("Good film");

        ResponseEntity<RatingResponse> postResponse = restTemplate.postForEntity("/api/ratings", request, RatingResponse.class);
        assertThat(postResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        RatingResponse created = postResponse.getBody();
        assertNotNull(created);
        assertThat(created).isNotNull();
        Long ratingId = created.getId();
        assertThat(ratingId).isNotNull();

        ResponseEntity<RatingResponse[]> getResponse = restTemplate.getForEntity("/api/ratings/movie/1", RatingResponse[].class);
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        RatingResponse[] list = getResponse.getBody();
        assertNotNull(list);
        assertThat(list).isNotNull();
        assertThat(list.length).isGreaterThanOrEqualTo(1);
    }

    @Test
    public void testInvalidRatingValidation() {
        AddRatingRequest request = new AddRatingRequest();
        request.setMovieId(1L);
        request.setUserName("A"); // too short: min 2
        request.setStars(6); // invalid: >5

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<AddRatingRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<String> postResponse = restTemplate.postForEntity("/api/ratings", entity, String.class);
        assertThat(postResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
