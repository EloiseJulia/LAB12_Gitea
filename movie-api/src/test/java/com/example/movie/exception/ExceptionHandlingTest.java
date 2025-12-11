package com.example.movie.exception;

import com.example.movie.service.MovieService;
import com.example.movie.service.RatingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class ExceptionHandlingTest {

    @Autowired
    private MovieService movieService;

    @Autowired
    private RatingService ratingService;

    @Test
    void movieNotFoundException_shouldBeThrownWhenMovieDoesNotExist() {
        // Test that MovieNotFoundException is thrown when trying to get a non-existent movie
        assertThrows(MovieNotFoundException.class, () -> {
            movieService.getMovieById(999L);
        });
    }

    @Test
    void movieNotFoundException_shouldBeThrownWhenAddingRatingToNonExistentMovie() {
        // Test that MovieNotFoundException is thrown when trying to add a rating to a non-existent movie
        assertThrows(MovieNotFoundException.class, () -> {
            ratingService.addRating(new com.example.movie.dto.AddRatingRequest(999L, "Test User", 5, "Great movie!"));
        });
    }
}