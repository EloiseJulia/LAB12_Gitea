package com.movies.movie_api.service;

import com.movies.movie_api.dto.response.MovieResponse;
import com.movies.movie_api.dto.response.RatingResponse;
import com.movies.movie_api.exception.MovieNotFoundException;
import com.movies.movie_api.model.Movie;
import com.movies.movie_api.model.Rating;
import com.movies.movie_api.repository.MovieRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private RatingService ratingService;

    @InjectMocks
    private MovieService movieService;

    @Test
    void create_ShouldReturnSavedMovie() {
        Movie movie = new Movie("Inception", "Nolan", 2010, "Sci-Fi");

        when(movieRepository.save(any(Movie.class))).thenReturn(movie);

        Movie created = movieService.create(movie);

        assertNotNull(created);
        assertEquals("Inception", created.getTitle());
    }

    @Test
    void getMovieWithRatings_ShouldReturnResponse_WhenFound() {
        Movie movie = new Movie("Inception", "Nolan", 2010, "Sci-Fi");

        Rating rating = new Rating(movie, "User1", 5, "Great");
        movie.setRatings(List.of(rating));

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        when(ratingService.toResponse(any(Rating.class)))
                .thenReturn(new RatingResponse("User1", 5, "Great", null));

        MovieResponse response = movieService.getMovieWithRatings(1L);

        assertNotNull(response);
        assertEquals("Inception", response.getTitle());
        assertEquals(5.0, response.getAverageRating());
    }

    @Test
    void getMovieWithRatings_ShouldThrowException_WhenNotFound() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(MovieNotFoundException.class,
                () -> movieService.getMovieWithRatings(99L));
    }
}
