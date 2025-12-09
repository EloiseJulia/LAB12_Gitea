package com.movies.controller;

import com.movies.dto.AddRatingRequest;
import com.movies.dto.RatingResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class RatingControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void addRating_andGetRatings() {
        AddRatingRequest req = new AddRatingRequest(1L, "tester", 4, "good");
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/json");
        HttpEntity<AddRatingRequest> ent = new HttpEntity<>(req, headers);

        ResponseEntity<RatingResponse> post = restTemplate.postForEntity("/api/ratings", ent, RatingResponse.class);
        assertThat(post.getStatusCode().is2xxSuccessful()).isTrue();
        RatingResponse created = post.getBody();
        assertThat(created).isNotNull();
        assertThat(created.getUserName()).isEqualTo("tester");

        ResponseEntity<RatingResponse[]> list = restTemplate.getForEntity("/api/ratings/movie/1", RatingResponse[].class);
        assertThat(list.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(list.getBody()).isNotNull();
    }
}
