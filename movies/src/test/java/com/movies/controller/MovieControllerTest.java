package com.movies.controller;

import com.movies.model.Movie;
import com.movies.model.Rating;
import com.movies.repository.MovieRepository;
import com.movies.repository.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MovieControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @BeforeEach
    void setup() {
        ratingRepository.deleteAll();
        movieRepository.deleteAll();
    }

    @Test
    void getAllMovies_returnsSavedMovie() {
        Movie movie = new Movie("Integration Title", "Dir", 2019, "Action");
        movie = movieRepository.save(movie);

        Rating r = new Rating(movie, "intuser", 5, "Good");
        ratingRepository.save(r);

        ResponseEntity<MovieResponse[]> resp = restTemplate.getForEntity("/api/movies", MovieResponse[].class);

        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        MovieResponse[] body = resp.getBody();
        assertThat(body).isNotNull();
        assertThat(body.length).isEqualTo(1);
        assertThat(body[0].getTitle()).isEqualTo("Integration Title");
    }

    @Test
    void getAverageRating_returnsCalculatedAverage() {
        Movie movie = new Movie("AvgTitle", "Dir", 2018, "Drama");
        movie = movieRepository.save(movie);

        ratingRepository.save(new Rating(movie, "u1", 3, "a"));
        ratingRepository.save(new Rating(movie, "u2", 4, "b"));

        ResponseEntity<Double> resp = restTemplate.getForEntity("/api/movies/" + movie.getId() + "/average",
                Double.class);

        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        Double avg = resp.getBody();
        assertThat(avg).isEqualTo(3.5);
    }

    // Local DTO mirror to avoid import cycle in test compile
    public static class MovieResponse {
        private Long id;
        private String title;
        private String director;
        private Integer releaseYear;
        private String genre;
        private Double averageRating;
        private Integer totalRatings;

        public MovieResponse() {
        }

        public Long getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getDirector() {
            return director;
        }

        public Integer getReleaseYear() {
            return releaseYear;
        }

        public String getGenre() {
            return genre;
        }

        public Double getAverageRating() {
            return averageRating;
        }

        public Integer getTotalRatings() {
            return totalRatings;
        }
    }
}
